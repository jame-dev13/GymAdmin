package com.jame.dev.gymApp.features.subscription.application.dto;

import java.util.UUID;

public record SubscriptionActor(
   UUID ownerId,
   String owerName
) {
}
