package com.jame.dev.gymApp.features.payments.application.type;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.jame.dev.gymApp.features.subscription.api.response.SubscriptionResponse;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;

public record CompletedCheckoutResult(
   @JsonProperty("paymentStatus") PaymentStatus paymentStatus,
   @JsonProperty("subscription") SubscriptionResponse subscription
   ) {
}
