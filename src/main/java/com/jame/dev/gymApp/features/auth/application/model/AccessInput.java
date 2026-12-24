package com.jame.dev.gymApp.features.auth.application.model;

import java.util.UUID;

public record AccessInput(
   UUID userId, String subject
) {
}
