package ru.master.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.master.service.constant.ClientOrderStatus;
import ru.master.service.constant.MasterOrderStatus;
import ru.master.service.model.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepo extends JpaRepository<Order, UUID>, JpaSpecificationExecutor<Order> {

    Optional<Order> findByIdAndClientProfileId(UUID id, UUID clientProfileId);

    Optional<Order> findByIdAndMasterProfileId(UUID orderId, UUID id);

    @Query("SELECT o " +
            "FROM Order o " +
            "WHERE o.masterProfile.id = :masterId " +
            "AND o.masterOrderStatus = :status " +
            "AND o.clientProfile.id IS NOT NULL " +
            "ORDER BY o.createdAt DESC")
    Optional<List<Order>> findCompletedOrdersByMaster(@Param("masterId") UUID masterId,
                                                      @Param("status") MasterOrderStatus status);



    int countByMasterProfileIdAndMasterOrderStatusAndClosedAtBetween(UUID masterId,
                                                                     MasterOrderStatus masterOrderStatus,
                                                                     Instant monthAgo,
                                                                     Instant now);

    int countByMasterProfileIdAndMasterOrderStatus(UUID masterId, MasterOrderStatus masterOrderStatus);

    int countByCityIdAndClientOrderStatus(UUID cityId, ClientOrderStatus clientOrderStatus);

    int countByCityId(UUID id);

    int countByCityIdAndCreatedAtBetween(UUID id, Instant monthAgo, Instant now);

    int countByClientOrderStatusIn(List<ClientOrderStatus> clientOrderStatus);

    List<Order> findAllByClientOrderStatus(ClientOrderStatus clientOrderStatus);

    Optional<List<Order>> findAllByCityIdAndMasterOrderStatusOrderByCreatedAtDesc(UUID id, MasterOrderStatus masterOrderStatus);

    @Query("SELECT o FROM Order o " +
            "WHERE o.masterProfile.id = :masterId " +
            "AND o.masterOrderStatus IN :statuses " +
            "AND o.clientProfile.id IS NOT NULL " +
            "ORDER BY o.createdAt DESC")
    List<Order> findAllByMasterIdAndOrderStatus(
            @Param("masterId") UUID masterId,
            @Param("statuses") List<MasterOrderStatus> statuses
    );


    Optional<List<Order>> findAllByClientProfileIdOrderByCreatedAtDesc(UUID id);

    int countByClientProfileId(UUID id);

    int countByClientProfileIdAndClientOrderStatus(UUID id, ClientOrderStatus clientOrderStatus);

    @Query("SELECT COUNT(o) FROM Order o")
    long countAllOrders();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.closedAt IS NOT NULL")
    long countClosedOrders();

    @Query("SELECT o.city.name, COUNT(o) FROM Order o GROUP BY o.city.name")
    List<Object[]> countOrdersByCity();

    @Query("""
    SELECT COALESCE(SUM(o.price), 0)
    FROM Order o
    WHERE o.closedAt IS NOT NULL AND EXTRACT(MONTH FROM o.closedAt) = :month 
    AND EXTRACT(YEAR FROM o.closedAt) = :year
    """)
    BigDecimal totalClosedOrderSumThisMonth(@Param("month") int month, @Param("year") int year);

    @Query("SELECT COALESCE(SUM(o.price), 0) FROM Order o WHERE o.closedAt IS NOT NULL")
    BigDecimal totalRevenue();
}
