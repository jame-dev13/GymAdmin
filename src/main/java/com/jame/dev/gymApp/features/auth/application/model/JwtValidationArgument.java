package com.jame.dev.gymApp.features.auth.application.model;

import java.util.UUID;

public record JwtValidationArgument(
   String token, String subject, UUID userId
) {
}
