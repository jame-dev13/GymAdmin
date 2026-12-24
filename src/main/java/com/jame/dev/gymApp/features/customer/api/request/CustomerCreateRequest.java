package com.jame.dev.gymApp.features.customer.api.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CustomerCreateRequest(
   @JsonProperty("userId")
   @NotNull(message = "'userId' is required")
   UUID userId
) {
}
