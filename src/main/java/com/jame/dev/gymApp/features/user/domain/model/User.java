package com.jame.dev.gymApp.features.user.domain.model;

import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, cacheStrategy = EqualsAndHashCode.CacheStrategy.LAZY)
public class User {

   @EqualsAndHashCode.Include
   private UUID id;
   private String name;
   private String email;

   @ToString.Exclude
   private String password;

   private AuthProvider provider;

   @Builder.Default
   private Set<Role> roles = new HashSet<>();

   private Instant createdAt;

   private UUID customerId;

   public void apply(final String name, final String email, final Set<Role> roles) {
      this.name = name;
      this.email = email;
      this.roles = roles;
   }

   public void applyCredentials(final String name, final String email, final String password) {
      this.name = name;
      this.email = email;
      this.password = password;
   }

}
