package com.jame.dev.gymApp.features.audit.application.model;

import java.util.UUID;

public record LogoutResult(
   UUID userId, String username
) {
}
