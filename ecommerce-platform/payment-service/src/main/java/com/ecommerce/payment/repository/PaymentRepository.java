package com.ecommerce.payment.repository;

import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.domain.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for Payment.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    /**
     * Find payment by order ID
     */
    Optional<Payment> findByOrderId(UUID orderId);

    /**
     * Find payment by provider transaction ID
     */
    Optional<Payment> findByProviderTransactionId(String transactionId);

    /**
     * Find payments by customer ID
     */
    Page<Payment> findByCustomerId(UUID customerId, Pageable pageable);

    /**
     * Find payments by status
     */
    Page<Payment> findByStatus(PaymentStatus status, Pageable pageable);

    /**
     * Find payments by payment method
     */
    Page<Payment> findByPaymentMethod(String paymentMethod, Pageable pageable);

    /**
     * Find payments by date range
     */
    @Query("SELECT p FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate")
    Page<Payment> findByDateRange(@Param("startDate") Instant startDate,
                                  @Param("endDate") Instant endDate,
                                  Pageable pageable);

    /**
     * Find failed payments
     */
    List<Payment> findByStatus(PaymentStatus status);

    /**
     * Count payments by status
     */
    long countByStatus(PaymentStatus status);

    /**
     * Find pending payments older than specified time
     */
    @Query("SELECT p FROM Payment p WHERE p.status = 'PENDING' AND p.initiatedAt < :cutoffTime")
    List<Payment> findStalePendingPayments(@Param("cutoffTime") Instant cutoffTime);
}
