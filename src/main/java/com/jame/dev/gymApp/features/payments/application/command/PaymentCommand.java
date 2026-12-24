package com.jame.dev.gymApp.features.payments.application.command;

import lombok.Builder;

import java.util.UUID;

@Builder
public record PaymentCommand(
   String sessionId,
   String intentId,
   String subscriptionSessionId,
   boolean isPhysical,
   UUID subscriptionId
) {
}
