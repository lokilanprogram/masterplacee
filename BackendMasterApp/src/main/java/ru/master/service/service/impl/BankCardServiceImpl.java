package ru.master.service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.master.service.exception.AppException;
import ru.master.service.model.BankCard;
import ru.master.service.model.MasterProfile;
import ru.master.service.model.dto.request.AddCardReqDto;
import ru.master.service.model.dto.response.BankCardResDto;
import ru.master.service.repository.BankCardRepo;
import ru.master.service.repository.MasterProfileRepo;
import ru.master.service.service.BankCardService;
import ru.master.service.util.AuthUtil;
import ru.master.service.util.CardValidationUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BankCardServiceImpl implements BankCardService {

    private final BankCardRepo bankCardRepo;
    private final MasterProfileRepo masterProfileRepo;
    private final AuthUtil authUtil;

    @Override
    @Transactional
    public BankCardResDto addCard(AddCardReqDto reqDto) {
        UUID userId = authUtil.getAuthenticatedUser().getId();
        MasterProfile master = masterProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new AppException("Master profile not found", HttpStatus.NOT_FOUND));

        // Проверка лимита на изменение карты (1 раз в месяц)
        LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);
        if (bankCardRepo.existsByMasterProfileIdAndLastUpdatedAfter(master.getId(), oneMonthAgo)) {
            throw new AppException("You can change card only once per month", HttpStatus.BAD_REQUEST);
        }

        // Валидация и маскирование карты
        CardValidationUtil.CardInfo cardInfo = CardValidationUtil.validateAndMaskCard(reqDto.getCardNumber());

        // Деактивируем все предыдущие карты
        List<BankCard> existingCards = bankCardRepo.findByMasterProfileId(master.getId());
        existingCards.forEach(card -> card.setActive(false));
        bankCardRepo.saveAll(existingCards);

        // Сохраняем новую карту
        BankCard newCard = BankCard.builder()
                .masterProfile(master)
                .cardMask(cardInfo.getMaskedCard())
                .cardType(cardInfo.getCardType())
                .isActive(true)
                .lastUpdated(LocalDateTime.now())
                .build();

        bankCardRepo.save(newCard);

        return mapToDto(newCard);
    }

    @Override
    public List<BankCardResDto> getCards() {
        UUID userId = authUtil.getAuthenticatedUser().getId();
        MasterProfile master = masterProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new AppException("Master profile not found", HttpStatus.NOT_FOUND));

        return bankCardRepo.findByMasterProfileId(master.getId()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteCard(UUID cardId) {
        UUID userId = authUtil.getAuthenticatedUser().getId();
        MasterProfile master = masterProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new AppException("Master profile not found", HttpStatus.NOT_FOUND));

        BankCard card = bankCardRepo.findByIdAndMasterProfileId(cardId, master.getId())
                .orElseThrow(() -> new AppException("Card not found", HttpStatus.NOT_FOUND));

        bankCardRepo.delete(card);
    }

    private BankCardResDto mapToDto(BankCard card) {
        return BankCardResDto.builder()
                .id(card.getId())
                .cardMask(card.getCardMask())
                .cardType(card.getCardType())
                .isActive(card.isActive())
                .lastUpdated(card.getLastUpdated())
                .build();
    }
}