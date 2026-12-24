package com.jame.dev.gymApp.features.subscription.domain.event;

import java.time.LocalDate;

import java.util.UUID;

public record SubscriptionFinalizedEvent(
   UUID subscriptionId,
   LocalDate endingPeriodDate
) {
}
