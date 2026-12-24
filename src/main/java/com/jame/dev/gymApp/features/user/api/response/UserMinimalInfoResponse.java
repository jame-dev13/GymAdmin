package com.jame.dev.gymApp.features.user.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record UserMinimalInfoResponse(
   @JsonProperty("id") UUID id,
   @JsonProperty("name") String name,
   @JsonProperty("email") String email
) {
}
