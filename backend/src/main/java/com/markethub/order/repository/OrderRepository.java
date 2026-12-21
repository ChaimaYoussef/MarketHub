package com.markethub.order.repository;

import com.markethub.order.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByBuyerEmailIgnoreCaseOrderByCreatedAtDesc(String email, Pageable pageable);

    Optional<Order> findByOrderNumber(String orderNumber);

    Optional<Order> findByExternalPaymentId(String externalPaymentId);

    @Query("""
        SELECT DISTINCT o FROM Order o
        JOIN o.items i
        WHERE LOWER(i.shop.owner.email) = LOWER(:sellerEmail)
        ORDER BY o.createdAt DESC
    """)
    Page<Order> findSellerOrders(@Param("sellerEmail") String sellerEmail, Pageable pageable);

    @Query("""
        SELECT DISTINCT o FROM Order o
        JOIN o.items i
        WHERE i.shop.id = :shopId
        ORDER BY o.createdAt DESC
    """)
    Page<Order> findByShopId(@Param("shopId") Long shopId, Pageable pageable);
}
