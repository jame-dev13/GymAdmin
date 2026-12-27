package com.jame.dev.gymApp.user.domain.model;

import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import com.jame.dev.gymApp.features.user.domain.model.Role;
import com.jame.dev.gymApp.features.user.domain.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Domain: User")
class UserTest {

   private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
   private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");
   private static final UUID CUSTOMER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

   private User.UserBuilder aUser() {
      return User.builder()
         .id(USER_ID)
         .name("John Doe")
         .email("john@mail.com")
         .password("encoded-secret")
         .provider(AuthProvider.LOCAL)
         .roles(new HashSet<>(Set.of(Role.USER)))
         .createdAt(CREATED_AT)
         .customerId(CUSTOMER_ID);
   }

   @Nested
   @DisplayName("Construction and builder defaults")
   class ConstructionTests {

      @Test
      @DisplayName("new User() initializes an empty mutable roles set")
      void newInstance_initializesEmptyRoles() {
         final User user = new User();

         assertNotNull(user.getRoles());
         assertTrue(user.getRoles().isEmpty());
         user.getRoles().add(Role.USER);
         assertTrue(user.getRoles().contains(Role.USER));
      }

      @Test
      @DisplayName("builder keeps every provided field and defaults to a non-null roles set")
      void builder_preservesFields() {
         final User user = aUser().build();

         assertEquals(USER_ID, user.getId());
         assertEquals("John Doe", user.getName());
         assertEquals("john@mail.com", user.getEmail());
         assertEquals("encoded-secret", user.getPassword());
         assertEquals(AuthProvider.LOCAL, user.getProvider());
         assertEquals(Set.of(Role.USER), user.getRoles());
         assertEquals(CREATED_AT, user.getCreatedAt());
         assertEquals(CUSTOMER_ID, user.getCustomerId());
      }

      @Test
      @DisplayName("builder default roles set is never shared between users")
      void builder_defaultRolesAreIndependentPerInstance() {
         final User first = User.builder().name("First").build();
         final User second = User.builder().name("Second").build();

         first.getRoles().add(Role.ADMIN);

         assertNotNull(second.getRoles());
         assertTrue(second.getRoles().isEmpty());
         assertEquals(Set.of(Role.ADMIN), first.getRoles());
      }
   }

   @Nested
   @DisplayName("apply(name, email, roles)")
   class ApplyTests {

      @Test
      @DisplayName("replaces only name, email and roles, preserving identity and credentials")
      void apply_updatesEditableFieldsOnly() {
         final User user = aUser().build();
         final Set<Role> newRoles = new HashSet<>(Set.of(Role.ADMIN, Role.USER));

         user.apply("Jane Doe", "jane@mail.com", newRoles);

         assertEquals("Jane Doe", user.getName());
         assertEquals("jane@mail.com", user.getEmail());
         assertSame(newRoles, user.getRoles());
         assertEquals(USER_ID, user.getId());
         assertEquals("encoded-secret", user.getPassword());
         assertEquals(AuthProvider.LOCAL, user.getProvider());
         assertEquals(CREATED_AT, user.getCreatedAt());
         assertEquals(CUSTOMER_ID, user.getCustomerId());
      }

      @Test
      @DisplayName("accepts a null roles set without falling back to the previous roles")
      void apply_withNullRoles_overwritesRolesWithNull() {
         final User user = aUser().build();

         user.apply("Jane Doe", "jane@mail.com", null);

         assertNull(user.getRoles());
      }
   }

   @Nested
   @DisplayName("applyCredentials(name, email, password)")
   class ApplyCredentialsTests {

      @Test
      @DisplayName("replaces only name, email and password, preserving roles and provider")
      void applyCredentials_updatesCredentialsOnly() {
         final User user = aUser().build();
         final Set<Role> originalRoles = user.getRoles();

         user.applyCredentials("Jane Doe", "jane@mail.com", "new-encoded-secret");

         assertEquals("Jane Doe", user.getName());
         assertEquals("jane@mail.com", user.getEmail());
         assertEquals("new-encoded-secret", user.getPassword());
         assertSame(originalRoles, user.getRoles());
         assertEquals(USER_ID, user.getId());
         assertEquals(AuthProvider.LOCAL, user.getProvider());
         assertEquals(CREATED_AT, user.getCreatedAt());
         assertEquals(CUSTOMER_ID, user.getCustomerId());
      }
   }

   @Nested
   @DisplayName("Identity semantics")
   class IdentityTests {

      @Test
      @DisplayName("two users with the same id are equal regardless of the other fields")
      void equals_usesOnlyId() {
         final User first = aUser().build();
         final User sameIdDifferentData = User.builder()
            .id(USER_ID)
            .name("Another Name")
            .email("another@mail.com")
            .build();

         assertEquals(first, sameIdDifferentData);
         assertEquals(first.hashCode(), sameIdDifferentData.hashCode());
      }

      @Test
      @DisplayName("two users with different ids are not equal even when data matches")
      void equals_differentId_isNotEqual() {
         final User first = aUser().build();
         final User other = aUser().id(UUID.randomUUID()).build();

         assertNotEquals(first, other);
      }

      @Test
      @DisplayName("a user is equal to itself and never equal to null or another type")
      void equals_reflexiveAndNullSafe() {
         final User user = aUser().build();

         assertEquals(user, user);
         assertNotEquals(null, user);
      }

      @Test
      @DisplayName("toString exposes user data but excludes the password")
      void toString_excludesPassword() {
         final User user = aUser().password("top-secret-password").build();

         final String text = user.toString();

         assertTrue(text.contains("John Doe"));
         assertTrue(text.contains("john@mail.com"));
         assertFalse(text.contains("top-secret-password"));
      }
   }
}
