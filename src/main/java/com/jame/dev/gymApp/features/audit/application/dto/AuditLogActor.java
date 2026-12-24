package com.jame.dev.gymApp.features.audit.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record AuditLogActor(
   @JsonProperty("userId") String userId,
   @JsonProperty("username") String username
) {
}
