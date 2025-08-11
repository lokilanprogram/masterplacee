package ru.master.service.model.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class WithdrawalReqDto {
    private UUID cardId;
    private BigDecimal amount;
}