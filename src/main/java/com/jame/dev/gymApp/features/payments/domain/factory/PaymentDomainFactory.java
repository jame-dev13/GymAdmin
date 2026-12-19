package com.jame.dev.gymApp.features.payments.domain.factory;

import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentMethod;
import com.jame.dev.gymApp.features.payments.domain.event.PaymentEvent;
import org.springframework.stereotype.Component;

@Component
public class PaymentDomainFactory {

   public Payment fromPaymentEvent(PaymentEvent paymentEvent) {
      return Payment.builder()
         .stripeSessionId(paymentEvent.sessionId())
         .stripePaymentIntentId(paymentEvent.intentId())
         .stripeSubscriptionId(paymentEvent.subscriptionId())
         .amount(paymentEvent.subscriptionEntity().getMembership().getPrice())
         .currency("mx")
         .paymentStatus(paymentEvent.paymentStatus())
         .paymentMethod(paymentEvent.isPhysicSession() ? PaymentMethod.PHYSIC : PaymentMethod.ELECTRONIC)
         .customerId(paymentEvent.subscriptionEntity().getCustomer().getId())
         .subscriptionId(paymentEvent.subscriptionEntity().getId())
         .build();
   }
}
