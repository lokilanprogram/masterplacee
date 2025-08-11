package ru.master.service.model;

import jakarta.persistence.*;
import lombok.*;
import ru.master.service.auth.model.TimestampedEntity;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.experimental.FieldDefaults;
import lombok.AccessLevel;

@Entity
@Table(name = "bank_cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BankCard extends TimestampedEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_id", nullable = false)
    private MasterProfile masterProfile;

    @Column(nullable = false)
    private String cardMask; // "555555******4444"

    @Column(nullable = false)
    private String cardType; // VISA, MC, MIR

    @Column(nullable = false)
    private boolean isActive;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;
}