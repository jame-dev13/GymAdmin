package com.jame.dev.gymApp.features.audit.application.model;

import java.util.UUID;

public record SignInResult(
   UUID userId, String username
) {
}
