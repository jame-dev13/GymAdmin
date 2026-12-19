package com.jame.dev.gymApp.features.payments.application.handler;

import com.jame.dev.gymApp.features.auth.domain.exception.AlreadyExistsException;
import com.jame.dev.gymApp.features.payments.application.usecase.mutation.CompleteCheckoutUC;
import com.jame.dev.gymApp.features.payments.domain.event.CompletedCheckoutEvent;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;
import com.jame.dev.gymApp.features.payments.domain.repository.PaymentValidationRepository;
import com.jame.dev.gymApp.features.payments.infrastructure.stripe.exception.StripePayloadException;
import com.jame.dev.gymApp.features.payments.infrastructure.stripe.exception.StripeSessionSignatureVerificationException;
import com.jame.dev.gymApp.features.payments.infrastructure.stripe.handler.EventSessionDeserializerHandler;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(prefix = "stripe", name = "webhook-secret")
@RequiredArgsConstructor
public class StripeWebhookHandler {

   @Value("${stripe.webhook-secret}")
   private String webhookSecret;

   private final PaymentValidationRepository paymentValidationRepository;
   private final CompleteCheckoutUC completedCheckoutUseCase;

   public ResponseEntity<Void> handle(String payload, String signatureHeader) {
      final Event event;
      try {
         event = Webhook.constructEvent(payload, signatureHeader, webhookSecret);
      } catch (SignatureVerificationException e) {
         log.warn("Invalid Stripe webhook signature: {}", e.getMessage());
         throw new StripeSessionSignatureVerificationException("Cannot proceed with the payment.");
      }

      if(!"checkout.session.completed".equals(event.getType())){
         log.info("[HIT]: Event Type: {}", event.getType());
         return ResponseEntity.ok().build();
      }

      final Session session = EventSessionDeserializerHandler.handleDeserializeEvent(event);

      final String customerEmail = session.getMetadata().get("customerEmail");
      final String pricingIdStr = session.getMetadata().get("pricingId");

      if (customerEmail == null || pricingIdStr == null) {
         throw new StripePayloadException("Values not present in the payload.");
      }

      if (paymentValidationRepository.existsBySessionIdAndPaymentStatus(session.getId(), PaymentStatus.COMPLETED)) {
         throw new AlreadyExistsException("Payment already processed.");
      }

      final var chkEvent = new CompletedCheckoutEvent(
         session.getId(),
         session.getPaymentIntent(),
         session.getSubscription(),
         customerEmail
      );

      completedCheckoutUseCase.checkout(chkEvent);

      return ResponseEntity.ok().build();
   }
}
