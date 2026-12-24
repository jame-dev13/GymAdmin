package com.jame.dev.gymApp.features.auth.infrastructure.auth;

import org.springframework.security.core.Authentication;

import java.util.UUID;

public interface AuthenticationUserResolver {

   UUID resolveUserId(Authentication authentication);
}
