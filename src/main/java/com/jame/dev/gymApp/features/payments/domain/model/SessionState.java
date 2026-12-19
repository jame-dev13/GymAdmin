package com.jame.dev.gymApp.features.payments.domain.model;

import jakarta.annotation.Nullable;

public record SessionState(
   String sessionId,
   @Nullable String intentId,
   @Nullable String subscriptionSessionId,
   SessionStatus sessionStatus,
   String paymentUrl
) {
}
