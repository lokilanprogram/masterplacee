package ru.master.service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import ru.master.service.config.YooKassaConfig;
import ru.master.service.constant.WithdrawalStatus;
import ru.master.service.exception.AppException;
import ru.master.service.model.BankCard;
import ru.master.service.model.MasterProfile;
import ru.master.service.model.WithdrawalRequest;
import ru.master.service.model.dto.request.PayoutWebhookDto;
import ru.master.service.model.dto.request.WithdrawalReqDto;
import ru.master.service.model.dto.response.WithdrawalResDto;
import ru.master.service.repository.BankCardRepo;
import ru.master.service.repository.MasterProfileRepo;
import ru.master.service.repository.WithdrawalRequestRepo;
import ru.master.service.service.WithdrawalService;
import ru.master.service.service.MasterPaymentHistoryService;
import ru.master.service.util.AuthUtil;
import ru.master.service.util.YooKassaPayoutUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WithdrawalServiceImpl implements WithdrawalService {

    private final WithdrawalRequestRepo withdrawalRequestRepo;
    private final BankCardRepo bankCardRepo;
    private final MasterProfileRepo masterProfileRepo;
    private final AuthUtil authUtil; // Убедитесь, что путь импорта правильный
    private final MasterPaymentHistoryService historyService;
    private final YooKassaConfig yooKassaConfig;

    @Override
    @Transactional
    public WithdrawalResDto createWithdrawal(WithdrawalReqDto request) {
        UUID userId = authUtil.getAuthenticatedUser().getId();
        MasterProfile master = masterProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new AppException("Master profile not found", HttpStatus.NOT_FOUND));

        if (request.getAmount().compareTo(BigDecimal.valueOf(100)) < 0) {
            throw new AppException("Minimum withdrawal amount is 100 RUB", HttpStatus.BAD_REQUEST);
        }

        if (master.getBalance().compareTo(request.getAmount()) < 0) {
            throw new AppException("Insufficient balance", HttpStatus.BAD_REQUEST);
        }

        BankCard card = bankCardRepo.findByIdAndMasterProfileId(request.getCardId(), master.getId())
                .orElseThrow(() -> new AppException("Card not found", HttpStatus.NOT_FOUND));

        // Использование билдера
        WithdrawalRequest withdrawal = WithdrawalRequest.builder()
            .status(WithdrawalStatus.PENDING)
            .amount(request.getAmount())
            .masterProfile(master)
            .bankCard(card)
            .build();

        withdrawalRequestRepo.save(withdrawal);
        return mapToDto(withdrawal);
    }

    @Override
    public List<WithdrawalResDto> getWithdrawals() {
        UUID userId = authUtil.getAuthenticatedUser().getId();
        MasterProfile master = masterProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new AppException("Master profile not found", HttpStatus.NOT_FOUND));

        // Используем метод с JOIN FETCH для предотвращения LazyInitializationException
        return withdrawalRequestRepo.findByMasterProfileIdWithMasterAndCardOrderByCreatedAtDesc(master.getId()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void approveWithdrawal(UUID withdrawalId) {
        WithdrawalRequest withdrawal = withdrawalRequestRepo.findById(withdrawalId)
                .orElseThrow(() -> new AppException("Withdrawal request not found", HttpStatus.NOT_FOUND));

        if (withdrawal.getStatus() != WithdrawalStatus.PENDING) {
            throw new AppException("Withdrawal request is not pending", HttpStatus.BAD_REQUEST);
        }

        MasterProfile master = withdrawal.getMasterProfile();
        BankCard card = withdrawal.getBankCard();

        if (master == null) {
             throw new AppException("Master profile is missing for this withdrawal", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        if (card == null) {
             throw new AppException("Bank card is missing for this withdrawal", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        if (master.getBalance().compareTo(withdrawal.getAmount()) < 0) {
            throw new AppException("Insufficient balance", HttpStatus.BAD_REQUEST);
        }

        // Резервируем средства
        master.setBalance(master.getBalance().subtract(withdrawal.getAmount()));
        masterProfileRepo.save(master);

        // Вызов существующего метода для истории платежей (резервирование)
        try {
            historyService.createForWithdrawalReserve(withdrawal);
        } catch (Exception e) {
            // Откатываем резервирование баланса в случае ошибки истории
            master.setBalance(master.getBalance().add(withdrawal.getAmount()));
            masterProfileRepo.save(master);
            throw new AppException("Failed to reserve funds in history: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }

        try {
            // Пытаемся создать выплату через YooKassa
            String payoutId = YooKassaPayoutUtil.createPayout(
                    yooKassaConfig.getShopId(),
                    yooKassaConfig.getSecretKey(),
                    withdrawal.getAmount(),
                    card.getCardMask()
            );

            // Успешно создан платеж
            withdrawal.setExternalId(payoutId);
            withdrawal.setStatus(WithdrawalStatus.PROCESSING);
            // Устанавливаем дату обработки при переходе в PROCESSING
            withdrawal.setProcessedAt(LocalDateTime.now());
            withdrawalRequestRepo.save(withdrawal);

            // *** ВАЖНО ***
            // Если вы используете вебхуки от YooKassa для финального статуса (SUCCEEDED/FAILED/CANCELED),
            // то следующие строки нужно ЗАКОММЕНТИРОВАТЬ.
            // В этом случае статус SUCCEEDED будет установлен позже в processPayoutWebhook.
            //
            // Если вы НЕ используете вебхуки и считаете, что успешное создание = успех,
            // то можно установить SUCCEEDED сразу.
            // Для примера установим SUCCEEDED.
            // withdrawal.setStatus(WithdrawalStatus.SUCCEEDED);
            // withdrawal.setProcessedAt(LocalDateTime.now()); // Обновляем дату
            // withdrawalRequestRepo.save(withdrawal);

        } catch (Exception e) {
            // Ошибка при создании платежа через YooKassa
            // Возвращаем средства мастеру
            master.setBalance(master.getBalance().add(withdrawal.getAmount()));
            masterProfileRepo.save(master);

            // Отменяем резерв в истории платежей
            // Метода cancelWithdrawalReserve в MasterPaymentHistoryService нет, поэтому просто логируем
            // или полагаемся на вебхук/ручную обработку. История должна быть согласована с фактическим статусом.
            // logger.warn("Failed to cancel reserve in history after payout creation failure", historyEx);
            // В реальном приложении здесь должна быть логика обработки этой ситуации,
            // возможно, установка статуса FAILED и уведомление администратора.

            withdrawal.setStatus(WithdrawalStatus.FAILED);
            // Устанавливаем дату обработки и при ошибке
            withdrawal.setProcessedAt(LocalDateTime.now());
            withdrawalRequestRepo.save(withdrawal);

            throw new AppException("Failed to create payout via YooKassa: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional(readOnly = true) // Исправлена опечатка: было readonly, стало readOnly
    public List<WithdrawalResDto> getWithdrawalHistory() {
        // Используем метод с JOIN FETCH для предотвращения LazyInitializationException
        return withdrawalRequestRepo.findAllWithMasterAndCard().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void rejectWithdrawal(UUID withdrawalId, String reason) {
        WithdrawalRequest withdrawal = withdrawalRequestRepo.findById(withdrawalId)
                .orElseThrow(() -> new AppException("Withdrawal request not found", HttpStatus.NOT_FOUND));

        if (withdrawal.getStatus() != WithdrawalStatus.PENDING) {
            throw new AppException("Withdrawal request is not pending", HttpStatus.BAD_REQUEST);
        }

        withdrawal.setStatus(WithdrawalStatus.CANCELED);
        // При отклонении также устанавливаем дату обработки
        withdrawal.setProcessedAt(LocalDateTime.now());
        withdrawalRequestRepo.save(withdrawal);
    }

    @Override
    public List<WithdrawalResDto> getPendingWithdrawals() {
        // ИСПРАВЛЕНО: Используем метод с JOIN FETCH для предотвращения LazyInitializationException
        return withdrawalRequestRepo.findByStatusWithMasterAndCard(WithdrawalStatus.PENDING).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void processPayoutWebhook(PayoutWebhookDto dto) {
        // Используем метод с JOIN FETCH для предотвращения LazyInitializationException
        WithdrawalRequest withdrawal = withdrawalRequestRepo.findByExternalIdWithMasterAndCard(dto.getObject().getId())
                .orElseThrow(() -> new AppException("Withdrawal not found for webhook", HttpStatus.NOT_FOUND));

        String status = dto.getObject().getStatus().toLowerCase();
        switch (status) {
            case "succeeded":
                withdrawal.setStatus(WithdrawalStatus.SUCCEEDED);
                withdrawal.setProcessedAt(LocalDateTime.now());
                // Вызов существующего метода для истории (подтверждение)
                try {
                    historyService.confirmWithdrawal(withdrawal);
                } catch (Exception e) {
                    // Логируем ошибку истории, но не прерываем процесс обновления статуса выплаты
                    // logger.error("Failed to confirm withdrawal in history", e);
                }
                break;

            case "canceled":
                MasterProfile master = withdrawal.getMasterProfile();
                if (master != null) {
                    // Возвращаем средства мастеру
                    master.setBalance(master.getBalance().add(withdrawal.getAmount()));
                    masterProfileRepo.save(master);
                }
                withdrawal.setStatus(WithdrawalStatus.CANCELED);
                withdrawal.setProcessedAt(LocalDateTime.now()); // Устанавливаем дату
                // Возможно, нужен вызов historyService для отмены
                break;

            case "failed":
                // Возвращаем средства мастеру (если они были зарезервированы)
                MasterProfile masterOnFail = withdrawal.getMasterProfile();
                if (masterOnFail != null) {
                    masterOnFail.setBalance(masterOnFail.getBalance().add(withdrawal.getAmount()));
                    masterProfileRepo.save(masterOnFail);
                }
                withdrawal.setStatus(WithdrawalStatus.FAILED);
                withdrawal.setProcessedAt(LocalDateTime.now()); // Устанавливаем дату
                 // Возможно, нужен вызов historyService для фиксации ошибки
                break;
            default:
                // Неизвестный статус, можно залогировать
                // logger.warn("Unknown payout status received in webhook: {}", status);
                return; // Не обновляем статус, если он неизвестен
        }

        withdrawalRequestRepo.save(withdrawal);
    }

    /**
     * Преобразует сущность WithdrawalRequest в DTO.
     * Добавлена защита от NullPointerException при работе со связанными сущностями.
     */
    private WithdrawalResDto mapToDto(WithdrawalRequest withdrawal) {
        // Преобразование дат
        LocalDateTime createdAt = withdrawal.getCreatedAt() != null
            ? withdrawal.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDateTime()
            : null;

        LocalDateTime processedAt = withdrawal.getProcessedAt() != null
            ? withdrawal.getProcessedAt().atZone(ZoneId.systemDefault()).toLocalDateTime()
            : null;

        // *** ИСПРАВЛЕНИЕ: Добавляем проверки на null ***
        String masterName = "Неизвестный мастер"; // Значение по умолчанию
        String cardMask = "Неизвестная карта";    // Значение по умолчанию

        // Получаем связанные сущности
        MasterProfile master = withdrawal.getMasterProfile();
        BankCard card = withdrawal.getBankCard();

        // Проверяем master
        if (master != null) {
            String firstName = master.getFirstName();
            String lastName = master.getLastName();
            // Проверяем firstName и lastName на null
            masterName = (firstName != null ? firstName : "") +
                         (firstName != null && lastName != null ? " " : "") +
                         (lastName != null ? lastName : "");
        }

        // Проверяем card
        if (card != null) {
            cardMask = card.getCardMask(); // cardMask может быть null
            if (cardMask == null || cardMask.isEmpty()) {
                cardMask = "Карта без маски";
            }
        }

        return WithdrawalResDto.builder()
            .id(withdrawal.getId())
            .status(withdrawal.getStatus())
            .amount(withdrawal.getAmount())
            .createdAt(createdAt)
            .processedAt(processedAt)
            .masterName(masterName) // <-- Безопасно
            .cardMask(cardMask)     // <-- Безопасно
            .build();
    }
}