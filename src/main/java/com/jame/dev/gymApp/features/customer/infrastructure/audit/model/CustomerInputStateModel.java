package com.jame.dev.gymApp.features.customer.infrastructure.audit.model;

import java.util.UUID;

public record CustomerInputStateModel(
   UUID customerId,
   boolean isSub,
   boolean hasAddressInfoSettled
) {
}
