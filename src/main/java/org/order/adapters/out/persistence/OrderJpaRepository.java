package org.order.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {

    @Query("SELECT o FROM OrderEntity o LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<OrderEntity> findByIdWithItems(@Param("id") UUID id);

    @Modifying
    @Transactional
    @Query("UPDATE OrderEntity o SET o.status = :status WHERE o.id = :orderId")
    int updateStatus(@Param("orderId") UUID orderId, @Param("status") String status);

    @Modifying
    @Query("UPDATE OrderEntity o SET o.status = :status WHERE o.id IN :orderIds")
    int updateStatusBatch(@Param("orderIds") Collection<UUID> orderIds, @Param("status") String status);
}