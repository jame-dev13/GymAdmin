package com.jame.dev.gymApp.features.auth.domain.model;

import java.util.UUID;

public sealed interface AuthPrincipal permits UserPrincipal, CustomOAuth2User {

   UUID id();

   String username();
}
