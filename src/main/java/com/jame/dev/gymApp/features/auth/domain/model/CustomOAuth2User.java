package com.jame.dev.gymApp.features.auth.domain.model;

import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import lombok.Builder;
import lombok.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

@Builder
public record CustomOAuth2User(
   UUID id,
   String name,
   String username,
   AuthProvider provider,
   Map<String, Object> attributes,
   Collection<? extends GrantedAuthority> authorities
) implements OAuth2User, AuthPrincipal {

   @Override
   public @NonNull Map<String, Object> getAttributes() {
      return attributes;
   }

   @Override
   public @NonNull Collection<? extends GrantedAuthority> getAuthorities() {
      return authorities;
   }

   @Override
   public @NonNull String getName() {
      return this.username;
   }
}
