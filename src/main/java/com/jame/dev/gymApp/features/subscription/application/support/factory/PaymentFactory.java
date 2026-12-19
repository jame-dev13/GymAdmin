package com.jame.dev.gymApp.features.subscription.application.support.factory;

import com.jame.dev.gymApp.application.dto.PageDto;
import com.jame.dev.gymApp.features.payments.domain.event.PaymentEvent;
import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentMethod;
import com.jame.dev.gymApp.features.payments.infrastructure.persistence.PaymentEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentFactory {

   public PaymentEntity from(PaymentEvent paymentEvent) {
      return PaymentEntity.builder()
         .stripeSessionId(paymentEvent.sessionId())
         .stripePaymentIntentId(paymentEvent.intentId())
         .stripeSubscriptionId(paymentEvent.subscriptionId())
         .amount(paymentEvent.subscriptionEntity().getMembership().getPrice())
         .currency("mx")
         .status(paymentEvent.paymentStatus())
         .paymentMethod(paymentEvent.isPhysicSession() ? PaymentMethod.PHYSIC : PaymentMethod.ELECTRONIC)
         .subscription(paymentEvent.subscriptionEntity())
         .customer(paymentEvent.subscriptionEntity().getCustomer())
         .build();
   }

   public PageDto<Payment> fromPage(Page<Payment> page) {
      return PageDto.<Payment>builder()
         .content(page.getContent())
         .page(page.getNumber())
         .size(page.getSize())
         .totalElements(page.getTotalElements())
         .sortProperty(page.getSort().toString())
         .sortDirection(page.getSort().isSorted() ? "asc" : "desc")
         .build();
   }
}
