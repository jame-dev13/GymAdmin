package com.jame.dev.gymApp.features.payments.domain.repository;

import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;
import com.jame.dev.gymApp.features.payments.infrastructure.persistence.PaymentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;
import java.util.UUID;

public interface PaymentQueryRepository {

    Page<Payment> findPaymentPage(final long customerId, final String search, final Pageable pageable);

    Optional<Payment> findById(final UUID id);

    Optional<Payment> findByCustomerIdAndStatus(final Long customerId, final PaymentStatus paymentStatus);

    Optional<Payment> findByStripeSessionId(final String stripeSessionId);

    Page<Payment> findPage(final Specification<PaymentEntity> spec, final Pageable pageable);

    Optional<Payment> findLastPaymentByCustomerId(long customerId);
}
