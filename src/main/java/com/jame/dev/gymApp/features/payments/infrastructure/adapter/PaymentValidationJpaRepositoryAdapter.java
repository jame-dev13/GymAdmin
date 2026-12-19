package com.jame.dev.gymApp.features.payments.infrastructure.adapter;

import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;
import com.jame.dev.gymApp.features.payments.domain.repository.PaymentValidationRepository;
import com.jame.dev.gymApp.features.payments.infrastructure.persistence.PaymentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PaymentValidationJpaRepositoryAdapter implements PaymentValidationRepository {
   private final PaymentJpaRepository paymentJpaRepository;

   @Override
   public boolean existsBySessionIdAndPaymentStatus(String sessionId, PaymentStatus paymentStatus) {
      return paymentJpaRepository.existsByStripeSessionIdAndStatus(sessionId, paymentStatus);
   }
}
