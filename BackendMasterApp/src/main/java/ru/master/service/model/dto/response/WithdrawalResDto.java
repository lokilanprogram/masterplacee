package ru.master.service.model.dto.response;

import lombok.Builder;
import lombok.Data;
import ru.master.service.constant.WithdrawalStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class WithdrawalResDto {
    private UUID id;
    private WithdrawalStatus status;
    private BigDecimal amount;
    private UUID cardId;
    private LocalDateTime createdAt;
	private LocalDateTime processedAt;
	private String masterName;
    private String cardMask;
}