package ru.master.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.master.service.model.dto.request.AddCardReqDto;
import ru.master.service.model.dto.response.BankCardResDto;
import ru.master.service.service.BankCardService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
@Tag(name = "Bank Cards", description = "Управление банковскими картами для выплат")
public class BankCardController {

    private final BankCardService bankCardService;

    @Operation(
        summary = "Добавить карту",
        description = "Добавление новой банковской карты для получения выплат",
        responses = @ApiResponse(responseCode = "200", description = "Карта успешно добавлена")
    )
    @PostMapping
    public ResponseEntity<BankCardResDto> addCard(@RequestBody AddCardReqDto reqDto) {
        return ResponseEntity.ok(bankCardService.addCard(reqDto));
    }

    @Operation(
        summary = "Получить карты",
        description = "Получение списка привязанных банковских карт",
        responses = @ApiResponse(responseCode = "200", description = "Список карт получен")
    )
    @GetMapping
    public ResponseEntity<List<BankCardResDto>> getCards() {
        return ResponseEntity.ok(bankCardService.getCards());
    }

    @Operation(
        summary = "Удалить карту",
        description = "Удаление привязанной банковской карты",
        responses = @ApiResponse(responseCode = "200", description = "Карта успешно удалена")
    )
    @DeleteMapping("/{cardId}")
    public ResponseEntity<Void> deleteCard(
        @Parameter(description = "ID карты для удаления", required = true)
        @PathVariable UUID cardId) {
        bankCardService.deleteCard(cardId);
        return ResponseEntity.ok().build();
    }
}