package com.jame.dev.gymApp.features.payments.infrastructure.persistence;

import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentJpaRepository extends JpaRepository<PaymentEntity, UUID>, JpaSpecificationExecutor<PaymentEntity> {
   Optional<PaymentEntity> findByStripeSessionId(final String stripeSessionId);

   Optional<PaymentEntity> findByCustomer_User_EmailAndStatus(final String customerEmail, final PaymentStatus paymentStatus);

   Optional<PaymentEntity> findByCustomerIdAndStatus(final Long customerId, final PaymentStatus paymentStatus);

   boolean existsByStripeSessionIdAndStatus(final String sessionId, final PaymentStatus paymentStatus);

   List<PaymentEntity> findAllByStatusAndCreatedAtBefore(final PaymentStatus status, final Instant before);

   @NativeQuery(value = """
      SELECT p.*
      FROM payments p
      INNER JOIN customers c
            ON c.id = p.customer_id
      INNER JOIN users u
            ON u.id = c.id
      WHERE u.email = :userEmail AND
      (
        :search IS NULL OR TRIM(:search) = '' OR
        CAST(p.amount AS TEXT) ILIKE CONCAT('%', :search, '%') OR
        CAST(p.payment_method AS TEXT) ILIKE CONCAT('%', :search , '%') OR
        CAST(p.status AS TEXT) ILIKE CONCAT('%', :search , '%')
      )
      """,
      countQuery =
         """
               SELECT COUNT(*)
               FROM payments p
               INNER JOIN customers c
                  ON c.id = p.customer_id
               INNER JOIN users u
                  ON u.id = c.id
               WHERE u.email = :userEmail AND
                  (
                    :search IS NULL OR TRIM(:search) = '' OR
                    CAST(p.amount AS TEXT) ILIKE CONCAT('%', :search, '%') OR
                    CAST(p.payment_method AS TEXT) ILIKE CONCAT('%', :search , '%') OR
                    CAST(p.status AS TEXT) ILIKE CONCAT('%', :search , '%')
                  )
            """)
   Page<PaymentEntity> findAll(
      @Param("userEmail") final String userEmail,
      @Param("search") final String search,
      final Pageable pageable
   );

   Optional<PaymentEntity> findFirstByCustomer_IdOrderByCreatedAtDesc(Long customerId);
}
