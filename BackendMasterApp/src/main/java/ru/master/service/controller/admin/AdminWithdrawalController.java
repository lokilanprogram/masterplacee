package ru.master.service.controller.admin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.master.service.model.dto.response.WithdrawalResDto;
import ru.master.service.service.WithdrawalService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/withdrawals")
@RequiredArgsConstructor
@Tag(name = "Admin Withdrawals", description = "Администрирование выплат средств")
public class AdminWithdrawalController {

    private final WithdrawalService withdrawalService;

    @Operation(
        summary = "Подтвердить выплату",
        description = "Подтверждение выплаты средств мастеру администратором",
        responses = @ApiResponse(responseCode = "200", description = "Выплата успешно подтверждена")
    )
    @PatchMapping("/{withdrawalId}/approve")
    public ResponseEntity<Void> approveWithdrawal(
        @Parameter(description = "ID запроса на вывод", required = true)
        @PathVariable UUID withdrawalId) {
        withdrawalService.approveWithdrawal(withdrawalId);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Отклонить выплату",
        description = "Отклонение выплаты средств мастеру с указанием причины",
        responses = @ApiResponse(responseCode = "200", description = "Выплата успешно отклонена")
    )
    @PatchMapping("/{withdrawalId}/reject")
    public ResponseEntity<Void> rejectWithdrawal(
        @Parameter(description = "ID запроса на вывод", required = true)
        @PathVariable UUID withdrawalId,
        
        @Parameter(description = "Причина отклонения", required = true, example = "Недостаточно средств")
        @RequestParam String reason) {
        withdrawalService.rejectWithdrawal(withdrawalId, reason);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Ожидающие выплаты",
        description = "Получение списка выплат, ожидающих обработки администратором",
        responses = @ApiResponse(responseCode = "200", description = "Список выплат получен")
    )
    @GetMapping("/pending")
    public ResponseEntity<List<WithdrawalResDto>> getPendingWithdrawals() {
        return ResponseEntity.ok(withdrawalService.getPendingWithdrawals());
    }
	
	@Operation(
    summary = "История выплат",
    description = "Получение истории всех выплат",
    responses = @ApiResponse(responseCode = "200", description = "История выплат получена")
    )
    @GetMapping("/history")
    public ResponseEntity<List<WithdrawalResDto>> getWithdrawalHistory() {
        return ResponseEntity.ok(withdrawalService.getWithdrawalHistory());
    }
	
}