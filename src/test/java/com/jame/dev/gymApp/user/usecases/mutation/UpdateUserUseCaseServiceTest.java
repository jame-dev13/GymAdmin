package com.jame.dev.gymApp.user.usecases.mutation;

import com.jame.dev.gymApp.domain.exception.UnrelatedDataAccessException;
import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import com.jame.dev.gymApp.features.user.application.command.UserUpdateCommand;
import com.jame.dev.gymApp.features.user.application.service.mutation.UpdateUserUCService;
import com.jame.dev.gymApp.features.user.domain.exception.UserNotFoundException;
import com.jame.dev.gymApp.features.user.domain.model.Role;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.domain.repository.UserMutationRepository;
import com.jame.dev.gymApp.features.user.domain.repository.UserQueryRepository;
import com.jame.dev.gymApp.features.user.domain.repository.UserValidationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("UseCase: UpdateUserUCService")
class UpdateUserUseCaseServiceTest {

   private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
   private static final UUID CUSTOMER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
   private static final String EMAIL = "john@mail.com";
   private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");

   @Mock
   private UserQueryRepository userQueryRepository;

   @Mock
   private UserMutationRepository userMutationRepository;

   @Mock
   private UserValidationRepository userValidationRepository;

   @InjectMocks
   private UpdateUserUCService service;

   private final UserUpdateCommand command = UserUpdateCommand.builder()
      .userId(USER_ID)
      .name("John Updated")
      .email(EMAIL)
      .roles(Set.of(Role.USER, Role.ADMIN))
      .build();

   private User anExistingUser() {
      return User.builder()
         .id(USER_ID)
         .name("John")
         .email(EMAIL)
         .password("encoded-secret")
         .provider(AuthProvider.LOCAL)
         .roles(Set.of(Role.USER))
         .createdAt(CREATED_AT)
         .customerId(CUSTOMER_ID)
         .build();
   }

   @Nested
   @DisplayName("Success path")
   class SuccessTests {

      @Test
      @DisplayName("validates ownership of id+email, applies changes and returns the saved user")
      void update_whenIdAndEmailMatch_persistsUpdatedUser() {
         final User existing = anExistingUser();
         final User saved = User.builder()
            .id(USER_ID)
            .name("John Updated")
            .email(EMAIL)
            .roles(Set.of(Role.USER, Role.ADMIN))
            .build();

         given(userValidationRepository.existsByIdAndEmail(USER_ID, EMAIL)).willReturn(true);
         given(userQueryRepository.findById(USER_ID)).willReturn(Optional.of(existing));
         given(userMutationRepository.save(existing)).willReturn(saved);

         final User result = service.update(command);

         assertSame(saved, result);
         assertEquals("John Updated", existing.getName());
         assertEquals(EMAIL, existing.getEmail());
         assertEquals(Set.of(Role.USER, Role.ADMIN), existing.getRoles());
         assertEquals(USER_ID, existing.getId());
         assertEquals("encoded-secret", existing.getPassword());
         assertEquals(AuthProvider.LOCAL, existing.getProvider());
         assertEquals(CREATED_AT, existing.getCreatedAt());
         assertEquals(CUSTOMER_ID, existing.getCustomerId());
         verify(userValidationRepository).existsByIdAndEmail(USER_ID, EMAIL);
         verify(userValidationRepository, never()).existsByEmail(anyString());
         verify(userQueryRepository).findById(USER_ID);
         verify(userMutationRepository).save(existing);
         verifyNoMoreInteractions(userValidationRepository, userQueryRepository, userMutationRepository);
      }
   }

   @Nested
   @DisplayName("Validation and lookup errors")
   class ErrorTests {

      @Test
      @DisplayName("REGRESSION: rejects unrelated id/email pair using existsByIdAndEmail, not existsByEmail")
      void update_whenIdAndEmailDoNotMatch_throwsUnrelatedDataAccessException() {
         given(userValidationRepository.existsByIdAndEmail(USER_ID, EMAIL)).willReturn(false);

         final UnrelatedDataAccessException exception = assertThrows(
            UnrelatedDataAccessException.class,
            () -> service.update(command));

         assertTrue(exception.getMessage().contains(EMAIL));
         verify(userValidationRepository).existsByIdAndEmail(USER_ID, EMAIL);
         verify(userValidationRepository, never()).existsByEmail(anyString());
         verifyNoMoreInteractions(userValidationRepository);
         verifyNoInteractions(userQueryRepository, userMutationRepository);
      }

      @Test
      @DisplayName("throws UserNotFoundException when the validated user no longer exists")
      void update_whenUserDoesNotExist_throwsUserNotFoundException() {
         given(userValidationRepository.existsByIdAndEmail(USER_ID, EMAIL)).willReturn(true);
         given(userQueryRepository.findById(USER_ID)).willReturn(Optional.empty());

         final UserNotFoundException exception = assertThrows(
            UserNotFoundException.class,
            () -> service.update(command));

         assertTrue(exception.getMessage().contains(USER_ID.toString()));
         verify(userValidationRepository).existsByIdAndEmail(USER_ID, EMAIL);
         verify(userQueryRepository).findById(USER_ID);
         verifyNoMoreInteractions(userValidationRepository, userQueryRepository);
         verifyNoInteractions(userMutationRepository);
      }
   }
}
