// ru.master.service.repository.WithdrawalRequestRepo.java
package ru.master.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.master.service.constant.WithdrawalStatus;
import ru.master.service.model.WithdrawalRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WithdrawalRequestRepo extends JpaRepository<WithdrawalRequest, UUID> {

    // Новый метод с JOIN FETCH для поиска по статусу
    @Query("SELECT wr FROM WithdrawalRequest wr " +
           "JOIN FETCH wr.masterProfile mp " +
           "JOIN FETCH wr.bankCard bc " +
           "WHERE wr.status = :status")
    List<WithdrawalRequest> findByStatusWithMasterAndCard(@Param("status") WithdrawalStatus status);

    // Новый метод с JOIN FETCH для получения всех записей
    @Query("SELECT wr FROM WithdrawalRequest wr " +
           "JOIN FETCH wr.masterProfile mp " +
           "JOIN FETCH wr.bankCard bc")
    List<WithdrawalRequest> findAllWithMasterAndCard();

    // Новый метод с JOIN FETCH для поиска по внешнему ID
    @Query("SELECT wr FROM WithdrawalRequest wr " +
           "JOIN FETCH wr.masterProfile mp " +
           "JOIN FETCH wr.bankCard bc " +
           "WHERE wr.externalId = :externalId")
    Optional<WithdrawalRequest> findByExternalIdWithMasterAndCard(@Param("externalId") String externalId);

    // Новый метод с JOIN FETCH для поиска по ID мастера с сортировкой
    // *** ЭТОТ МЕТОД БЫЛ ДОБАВЛЕН ***
    @Query("SELECT wr FROM WithdrawalRequest wr " +
           "JOIN FETCH wr.masterProfile mp " +
           "JOIN FETCH wr.bankCard bc " +
           "WHERE wr.masterProfile.id = :masterProfileId " +
           "ORDER BY wr.createdAt DESC")
    List<WithdrawalRequest> findByMasterProfileIdWithMasterAndCardOrderByCreatedAtDesc(@Param("masterProfileId") UUID masterProfileId);

    // Старые методы, которые могут быть удалены, если не используются напрямую в других местах
    // List<WithdrawalRequest> findByStatus(WithdrawalStatus status);
    // Optional<WithdrawalRequest> findByExternalId(String externalId);
    // List<WithdrawalRequest> findByMasterProfileId(UUID masterId);
    // List<WithdrawalRequest> findByMasterProfileIdOrderByCreatedAtDesc(UUID masterProfileId);
}
