package com.jame.dev.gymApp.features.auth.api.request;

import java.util.UUID;

public record TokenIdResetPasswordRequest(
   String rawToken, UUID uid
) {
}
