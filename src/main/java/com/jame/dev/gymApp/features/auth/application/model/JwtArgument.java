package com.jame.dev.gymApp.features.auth.application.model;

import java.util.UUID;

public record JwtArgument(
   UUID userId, String subject, long expiration
) {
}
