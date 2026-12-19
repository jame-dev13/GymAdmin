package com.jame.dev.gymApp.features.payments.infrastructure.adapter;

import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.payments.domain.repository.PaymentMutationRepository;
import com.jame.dev.gymApp.features.payments.infrastructure.persistence.PaymentJpaMapper;
import com.jame.dev.gymApp.features.payments.infrastructure.persistence.PaymentJpaRepository;
import com.jame.dev.gymApp.features.subscription.domain.exception.SubscriptionNotFoundException;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionEntity;
import com.jame.dev.gymApp.features.subscription.infrastructure.persistence.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PaymentMutationJpaRepositoryAdapter implements PaymentMutationRepository {
   private final PaymentJpaRepository paymentJpaRepository;
   private final SubscriptionRepository subscriptionRepository;
   private final PaymentJpaMapper paymentJpaMapper;

   @Override
   public void save(Payment payment, SubscriptionEntity subscription) {
      paymentJpaRepository.saveAndFlush(paymentJpaMapper.toEntity(payment, subscription));
   }

   @Override
   public void save(Payment payment) {
      final SubscriptionEntity subscriptionEntity = subscriptionRepository.findById(payment.getSubscriptionId())
         .orElseThrow(SubscriptionNotFoundException::new);
      paymentJpaRepository.saveAndFlush(paymentJpaMapper.toEntity(payment, subscriptionEntity));
   }

   @Override
   public void deleteById(UUID id) {
      paymentJpaRepository.deleteById(id);
   }
}
