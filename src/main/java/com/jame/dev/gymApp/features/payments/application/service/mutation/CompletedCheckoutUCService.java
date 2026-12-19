package com.jame.dev.gymApp.features.payments.application.service.mutation;

import com.jame.dev.gymApp.features.audit.domain.model.AuditLogAction;
import com.jame.dev.gymApp.features.audit.domain.model.AuditLogEntityType;
import com.jame.dev.gymApp.features.audit.infrastructure.annotation.AuditLog;
import com.jame.dev.gymApp.features.payments.application.type.CompletedCheckoutResult;
import com.jame.dev.gymApp.features.payments.application.usecase.mutation.CompleteCheckoutUC;
import com.jame.dev.gymApp.features.payments.domain.event.CompletedCheckoutEvent;
import com.jame.dev.gymApp.features.payments.domain.exception.PaymentNotFoundException;
import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.payments.domain.repository.PaymentMutationRepository;
import com.jame.dev.gymApp.features.payments.domain.repository.PaymentQueryRepository;
import com.jame.dev.gymApp.features.payments.infrastructure.annotation.EvictOnCompleteCheckout;
import com.jame.dev.gymApp.features.payments.infrastructure.stripe.service.StripeCheckoutGateway;
import com.jame.dev.gymApp.features.subscription.application.support.mapper.SubscriptionMapper;
import com.jame.dev.gymApp.features.subscription.domain.exception.SubscriptionNotFoundException;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionEntity;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionStatus;
import com.jame.dev.gymApp.features.subscription.domain.repository.SubscriptionMutationRepository;
import com.jame.dev.gymApp.features.subscription.domain.repository.SubscriptionQueryRepository;
import com.jame.dev.gymApp.features.subscription.infrastructure.publisher.SubscriptionMutationEventPublisher;
import com.jame.dev.gymApp.infrastructure.async.AsyncResolver;
import com.jame.dev.gymApp.infrastructure.security.lock.CheckLockProcess;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Function;

@Slf4j
@Service
@RequiredArgsConstructor
@CheckLockProcess
public class CompletedCheckoutUCService implements CompleteCheckoutUC {
   private final PaymentMutationRepository paymentMutationRepository;
   private final PaymentQueryRepository paymentQueryRepository;
   private final SubscriptionQueryRepository subscriptionQueryRepository;
   private final SubscriptionMutationRepository subscriptionMutationRepository;
   private final SubscriptionMutationEventPublisher subscriptionMutationEventPublisher;
   private final SubscriptionMapper subscriptionMapper;
   private final StripeCheckoutGateway stripeCheckoutGateway;

   private final Function<SubscriptionStatus, SubscriptionStatus> subscriptionStatusResolver =
      status -> switch (status) {
         case ON_RENEWAL -> SubscriptionStatus.RENEWED;
         case NOT_PAID -> SubscriptionStatus.PAID;
         default -> throw new IllegalArgumentException(status + " status unreachable at this point.");
      };

   @Override
   @Transactional
   @EvictOnCompleteCheckout
   @AuditLog(
      entityType = AuditLogEntityType.SUBSCRIPTION,
      action = AuditLogAction.CHECKOUT,
      input = "#event",
      result = "#result"
   )
   public CompletedCheckoutResult checkout(CompletedCheckoutEvent event) {
      final var intentId = AsyncResolver.getResultAndThen(
         () -> this.stripeCheckoutGateway.getInvoiceFromSubscription(event.stripeSubscriptionId()),
         this.stripeCheckoutGateway::getIntentIdFromInvoice, 15);

      final Payment payment = paymentQueryRepository.findByStripeSessionId(event.stripeSessionId())
         .orElseThrow(PaymentNotFoundException::new);

      payment.authorizePayment();
      payment.setStripeIntentId(intentId);
      payment.setStripeSubscriptionId(event.stripeSubscriptionId());

      log.info("{}", payment);

      final SubscriptionEntity subscription = subscriptionQueryRepository.findById(payment.getSubscriptionId())
         .orElseThrow(() -> new SubscriptionNotFoundException("Subscription not found for payment: " + payment.getId()));

      subscription.setStatus(subscriptionStatusResolver.apply(subscription.getStatus()));

      final SubscriptionEntity subscriptionSaved = subscriptionMutationRepository.save(subscription);
      paymentMutationRepository.save(payment, subscriptionSaved);

      log.info("Payment status: {}", payment.getPaymentStatus());

      subscriptionMutationEventPublisher.publishSubscriptionMutated(subscriptionSaved);

      final var subscriptionRes = subscriptionMapper.toDto(subscriptionSaved);

      return new CompletedCheckoutResult(payment.getPaymentStatus(), subscriptionRes);
   }
}
