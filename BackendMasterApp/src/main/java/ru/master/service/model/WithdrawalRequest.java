package ru.master.service.model;

import jakarta.persistence.*;
import lombok.*;
import ru.master.service.auth.model.TimestampedEntity;
import ru.master.service.constant.WithdrawalStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.experimental.FieldDefaults;
import lombok.AccessLevel;

@Entity
@Table(name = "withdrawal_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WithdrawalRequest extends TimestampedEntity {

    @Enumerated(EnumType.STRING)
    private WithdrawalStatus status;

    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_id")
    private MasterProfile masterProfile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id")
    private BankCard bankCard;

    private String externalId; // ID выплаты в ЮKassa

    private LocalDateTime processedAt;
}