package ru.master.service.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.master.service.constant.VerificationStatus;
import ru.master.service.model.MasterProfile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MasterProfileRepo extends JpaRepository<MasterProfile, UUID>, JpaSpecificationExecutor<MasterProfile> {

   Optional<MasterProfile> findByUserId(UUID userId);

   boolean existsByUserId(UUID userId);

    @Query("""
        SELECT m FROM MasterProfile m
        JOIN m.user u
        WHERE u.verificationStatus = :status
        """)
    Page<MasterProfile> findAllByVerificationStatus(@Param("status") VerificationStatus status, Pageable pageable);

    @Query("""
        SELECT m FROM MasterProfile m
        JOIN m.user u
        WHERE m.city.id = :cityId AND u.verificationStatus = :status
        """)
    Page<MasterProfile> findByCityIdAndVerificationStatus(@Param("cityId") UUID cityId,
                                                          @Param("status") VerificationStatus status,
                                                          Pageable pageable);

    @Query("SELECT COUNT(m) FROM MasterProfile m")
    long countAllMasters();

    // Исправленный запрос для PostgreSQL
    @Query(value = """
     SELECT COUNT(m.id)
     FROM master_profiles m
     WHERE EXTRACT(MONTH FROM m.created_at) = :month 
     AND EXTRACT(YEAR FROM m.created_at) = :year
     """, nativeQuery = true)
    long countNewMastersThisMonth(@Param("month") int month, @Param("year") int year);

    @Query("""
    SELECT m.firstName, m.lastName, COUNT(o)
    FROM Order o
    JOIN o.masterProfile m
    WHERE o.closedAt IS NOT NULL
    GROUP BY m.id, m.user.phoneNumber
    ORDER BY COUNT(o) DESC
    """)
    List<Object[]> findTop3MastersByClosedOrders(Pageable pageable);

}
