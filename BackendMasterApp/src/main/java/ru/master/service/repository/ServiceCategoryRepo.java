package ru.master.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.master.service.model.ServiceCategory;

import java.util.List;
import java.util.UUID;

public interface ServiceCategoryRepo extends JpaRepository<ServiceCategory, UUID> {

    boolean existsByName(String name);

    List<ServiceCategory> findByIsVisibleTrueAndNameContainingIgnoreCaseOrderByNameDesc(String name);

    List<ServiceCategory> findAllByIsVisibleTrueOrderByNameDesc();

    @Query("SELECT sc FROM ServiceCategory sc ORDER BY sc.name DESC")
    List<ServiceCategory> findAll();
}
