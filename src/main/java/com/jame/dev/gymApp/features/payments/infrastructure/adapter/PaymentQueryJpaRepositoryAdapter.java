package com.jame.dev.gymApp.features.payments.infrastructure.adapter;

import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;
import com.jame.dev.gymApp.features.payments.domain.repository.PaymentQueryRepository;
import com.jame.dev.gymApp.features.payments.infrastructure.specification.PaymentSpecification;
import com.jame.dev.gymApp.features.payments.infrastructure.persistence.PaymentJpaMapper;
import com.jame.dev.gymApp.features.payments.infrastructure.persistence.PaymentJpaRepository;
import com.jame.dev.gymApp.features.payments.infrastructure.persistence.PaymentEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PaymentQueryJpaRepositoryAdapter implements PaymentQueryRepository {
   private final PaymentJpaRepository paymentJpaRepository;
   private final PaymentJpaMapper paymentJpaMapper;

   @Override
   public Page<Payment> findPaymentPage(UUID customerId, String search, Pageable pageable) {
      final var specification = PaymentSpecification.belongsToCustomer(customerId).and(PaymentSpecification.hasSearchIn(search));
      return paymentJpaRepository.findAll(specification, pageable)
         .map(paymentJpaMapper::toDomain);
   }

   @Override
   public Optional<Payment> findById(UUID id) {
      return paymentJpaRepository.findById(id).map(paymentJpaMapper::toDomain);
   }

   @Override
   public Optional<Payment> findByCustomerIdAndStatus(UUID customerId, PaymentStatus paymentStatus) {
      return paymentJpaRepository.findByCustomerIdAndStatus(customerId, paymentStatus).map(paymentJpaMapper::toDomain);
   }

   @Override
   public Optional<Payment> findByStripeSessionId(String stripeSessionId) {
      return paymentJpaRepository.findByStripeSessionId(stripeSessionId).map(paymentJpaMapper::toDomain);
   }

   @Override
   public Page<Payment> findPage(Specification<PaymentEntity> spec, Pageable pageable) {
      return paymentJpaRepository.findAll(spec, pageable).map(paymentJpaMapper::toDomain);
   }

   @Override
   public Optional<Payment> findLastPaymentByCustomerId(UUID customerId) {
      return paymentJpaRepository.findFirstByCustomer_IdOrderByCreatedAtDesc(customerId).map(paymentJpaMapper::toDomain);
   }
}
