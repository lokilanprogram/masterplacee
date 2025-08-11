package ru.master.service.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import ru.master.service.model.ClientProfile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClientProfileRepo extends JpaRepository<ClientProfile, UUID>, JpaSpecificationExecutor<ClientProfile> {

    Page<ClientProfile> findByCityId(UUID cityId, Pageable pageable);

    boolean existsByUserId(UUID userId);

    Optional<ClientProfile> findByUserId(UUID id);

    Optional<ClientProfile> findByReferralCode(String  referralCode);

    boolean existsByReferralCode(String referralCode);

    @Query("SELECT cp.city.name, COUNT(cp) FROM ClientProfile cp GROUP BY cp.city.name")
    List<Object[]> countUsersByCity();
}
