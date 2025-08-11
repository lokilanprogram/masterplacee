package ru.master.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.master.service.model.BankCard;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.UUID;

public interface BankCardRepo extends JpaRepository<BankCard, UUID> {
    List<BankCard> findByMasterProfileId(UUID masterId);
    Optional<BankCard> findByIdAndMasterProfileId(UUID cardId, UUID masterId);
    boolean existsByMasterProfileIdAndLastUpdatedAfter(UUID masterId, LocalDateTime date);
}