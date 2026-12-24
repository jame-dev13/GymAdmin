package com.jame.dev.gymApp.features.audit.application.model;

import java.util.UUID;

public record RegisterResult(
   UUID userId, String username
) {
}
