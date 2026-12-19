package com.jame.dev.gymApp.features.payments.application.service.mutation;

import com.jame.dev.gymApp.features.metrics.infrastructure.annotations.EvictPaymentMetrics;
import com.jame.dev.gymApp.features.payments.application.command.PaymentCommand;
import com.jame.dev.gymApp.features.payments.application.usecase.mutation.CreatePaymentUC;
import com.jame.dev.gymApp.features.payments.domain.event.PaymentEvent;
import com.jame.dev.gymApp.features.payments.domain.factory.PaymentDomainFactory;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;
import com.jame.dev.gymApp.features.payments.domain.repository.PaymentMutationRepository;
import com.jame.dev.gymApp.features.subscription.domain.exception.SubscriptionNotFoundException;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionEntity;
import com.jame.dev.gymApp.features.subscription.domain.repository.SubscriptionQueryRepository;
import com.jame.dev.gymApp.infrastructure.security.lock.CheckLockProcess;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@CheckLockProcess
public class CreatePaymentUCService implements CreatePaymentUC {
   private final PaymentMutationRepository paymentMutationRepository;
   private final SubscriptionQueryRepository subscriptionQueryRepository;
   private final PaymentDomainFactory paymentFactory;

   @Override
   @Transactional
   @EvictPaymentMetrics
   public void create(PaymentCommand command) {
      log.info("command: {}", command.toString());
      final SubscriptionEntity subscriptionEntity = subscriptionQueryRepository.findById(command.subscriptionId())
         .orElseThrow(() -> new SubscriptionNotFoundException("Subscription not found for id: " + command.subscriptionId()));

      final PaymentEvent paymentEvent = PaymentEvent.builder()
         .sessionId(command.sessionId())
         .intentId(command.intentId())
         .subscriptionId(command.subscriptionSessionId())
         .subscriptionEntity(subscriptionEntity)
         .paymentStatus(PaymentStatus.PENDING)
         .isPhysicSession(false)
         .build();

      log.info("evt: {}", paymentEvent.toString());
      final var map = paymentFactory.fromPaymentEvent(paymentEvent);
      log.info("map: {}", map.toString());
      paymentMutationRepository.save(map, subscriptionEntity);
   }
}
