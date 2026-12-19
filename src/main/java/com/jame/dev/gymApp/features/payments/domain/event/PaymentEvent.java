package com.jame.dev.gymApp.features.payments.domain.event;

import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionEntity;
import lombok.Builder;

@Builder
public record PaymentEvent(
   String sessionId,
   String intentId,
   String subscriptionId,
   SubscriptionEntity subscriptionEntity,
   PaymentStatus paymentStatus,
   boolean isPhysicSession
) {
}
