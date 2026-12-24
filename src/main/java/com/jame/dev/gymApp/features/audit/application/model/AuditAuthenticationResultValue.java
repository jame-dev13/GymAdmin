package com.jame.dev.gymApp.features.audit.application.model;

import lombok.Builder;

import java.util.UUID;

@Builder
public record AuditAuthenticationResultValue(
   UUID userId, String performedBy, String operation
) {
}
