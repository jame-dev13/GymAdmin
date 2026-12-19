package com.jame.dev.gymApp.features.payments.application.command;

import lombok.Builder;

@Builder
public record PaymentCommand(
   String sessionId,
   String intentId,
   String subscriptionSessionId,
   boolean isPhysical,
   long subscriptionId
) {
}
