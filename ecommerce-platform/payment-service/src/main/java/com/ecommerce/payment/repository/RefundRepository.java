package com.ecommerce.payment.repository;

import com.ecommerce.payment.domain.Refund;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Refund.
 */
@Repository
public interface RefundRepository extends JpaRepository<Refund, UUID> {

    /**
     * Find refunds by payment ID
     */
    List<Refund> findByPaymentId(UUID paymentId);

    /**
     * Find refund by order ID
     */
    Optional<Refund> findByOrderId(String orderId);

    /**
     * Find refunds by status
     */
    Page<Refund> findByStatus(String status, Pageable pageable);

    /**
     * Find pending refunds
     */
    @Query("SELECT r FROM Refund r WHERE r.status = 'PENDING'")
    List<Refund> findPendingRefunds();

    /**
     * Count refunds by payment ID
     */
    long countByPaymentId(UUID paymentId);
}
