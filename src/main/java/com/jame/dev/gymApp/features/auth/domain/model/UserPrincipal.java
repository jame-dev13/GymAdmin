package com.jame.dev.gymApp.features.auth.domain.model;

import lombok.Builder;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.UUID;

@Builder
public record UserPrincipal(
   UUID id,
   String name,
   String username,
   String password,
   Collection<? extends GrantedAuthority> authorities
) implements UserDetails, AuthPrincipal {

   @Override
   @NullMarked
   public Collection<? extends GrantedAuthority> getAuthorities() {
      return authorities;
   }

   @Override
   public @Nullable String getPassword() {
      return password;
   }

   @Override
   @NullMarked
   public String getUsername() {
      return username;
   }
}
