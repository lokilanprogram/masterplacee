package ru.master.service.model.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class BankCardResDto {
    private UUID id;
    private String cardMask;
    private String cardType;
    private boolean isActive;
    private LocalDateTime lastUpdated;
}