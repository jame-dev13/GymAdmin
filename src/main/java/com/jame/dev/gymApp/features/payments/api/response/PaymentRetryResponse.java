package com.jame.dev.gymApp.features.payments.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PaymentRetryResponse(
   @JsonProperty("sessionUrl") String sessionUrl
) {
}
