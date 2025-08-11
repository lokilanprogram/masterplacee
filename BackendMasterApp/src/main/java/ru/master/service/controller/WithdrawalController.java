package ru.master.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.master.service.model.dto.request.WithdrawalReqDto;
import ru.master.service.model.dto.response.WithdrawalResDto;
import ru.master.service.service.WithdrawalService;

import java.util.List;

@RestController
@RequestMapping("/withdrawals")
@RequiredArgsConstructor
@Tag(name = "Withdrawals", description = "Операции по выводу средств")
public class WithdrawalController {

    private final WithdrawalService withdrawalService;

    @Operation(
        summary = "Создать запрос на вывод",
        description = "Создание нового запроса на вывод средств на банковскую карту",
        responses = @ApiResponse(responseCode = "200", description = "Запрос на вывод создан")
    )
    @PostMapping
    public ResponseEntity<WithdrawalResDto> createWithdrawal(
        @Parameter(description = "Данные для вывода средств", required = true)
        @RequestBody WithdrawalReqDto request) {
        return ResponseEntity.ok(withdrawalService.createWithdrawal(request));
    }

    @Operation(
        summary = "История выводов",
        description = "Получение истории выводов средств для текущего пользователя",
        responses = @ApiResponse(responseCode = "200", description = "История выводов получена")
    )
    @GetMapping
    public ResponseEntity<List<WithdrawalResDto>> getWithdrawals() {
        return ResponseEntity.ok(withdrawalService.getWithdrawals());
    }
}