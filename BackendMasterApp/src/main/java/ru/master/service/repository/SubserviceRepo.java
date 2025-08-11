package ru.master.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.master.service.model.Subservice;

import java.util.List;
import java.util.UUID;

public interface SubserviceRepo extends JpaRepository<Subservice, UUID> {

    List<Subservice> findAllByServiceCategoryIdAndIsVisibleTrueOrderByNameDesc(UUID serviceId);

    List<Subservice> findAllByIdIn(List<UUID> ids);

    List<Subservice> findAllByServiceCategoryIdOrderByNameDesc(UUID serviceId);
}
