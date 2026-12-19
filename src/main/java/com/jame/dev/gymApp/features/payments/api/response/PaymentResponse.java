package com.jame.dev.gymApp.features.payments.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentMethod;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentResponse(
   @JsonProperty("id") UUID id,
   @JsonProperty("amount") BigDecimal amount,
   @JsonProperty("status") PaymentStatus status,
   @JsonProperty("paymentMethod") PaymentMethod paymentMethod,
   @JsonProperty("createdAt") String createdAt
) {
}
