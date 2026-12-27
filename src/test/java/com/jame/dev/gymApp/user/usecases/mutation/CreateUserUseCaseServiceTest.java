package com.jame.dev.gymApp.user.usecases.mutation;

import com.jame.dev.gymApp.domain.exception.NoActiveException;
import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import com.jame.dev.gymApp.features.auth.domain.exception.AlreadyExistsException;
import com.jame.dev.gymApp.features.user.application.command.UserCreateCommand;
import com.jame.dev.gymApp.features.user.application.factory.UserAppFactory;
import com.jame.dev.gymApp.features.user.application.service.mutation.CreateUserUCService;
import com.jame.dev.gymApp.features.user.domain.model.Role;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.domain.repository.UserMutationRepository;
import com.jame.dev.gymApp.features.user.domain.repository.UserValidationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("UseCase: CreateUserUCService")
class CreateUserUseCaseServiceTest {

   private static final String EMAIL = "john@mail.com";
   private static final UUID SAVED_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
   private static final UUID FACTORY_ID = UUID.fromString("99999999-9999-9999-9999-999999999999");

   @Mock
   private UserMutationRepository userMutationRepository;

   @Mock
   private UserValidationRepository userValidationRepository;

   @Mock
   private UserAppFactory userAppFactory;

   @InjectMocks
   private CreateUserUCService service;

   private final UserCreateCommand command = UserCreateCommand.builder()
      .name("John")
      .email(EMAIL)
      .password("secret")
      .authProvider(AuthProvider.LOCAL)
      .roles(Set.of(Role.USER))
      .build();

   @Nested
   @DisplayName("Success path")
   class SuccessTests {

      @Test
      @DisplayName("creates and persists the user, returning the id assigned by the repository")
      void create_whenEmailIsAvailable_persistsAndReturnsSavedId() {
         final User factoryUser = User.builder()
            .id(FACTORY_ID)
            .name("John")
            .email(EMAIL)
            .build();
         final User savedUser = User.builder()
            .id(SAVED_ID)
            .name("John")
            .email(EMAIL)
            .build();

         given(userValidationRepository.existsAndIsDeactivatedByEmail(EMAIL)).willReturn(false);
         given(userValidationRepository.existsByEmail(EMAIL)).willReturn(false);
         given(userAppFactory.createUserFromCmd(command)).willReturn(factoryUser);
         given(userMutationRepository.save(factoryUser)).willReturn(savedUser);

         final UUID result = service.create(command);

         assertEquals(SAVED_ID, result);
         verify(userValidationRepository).existsAndIsDeactivatedByEmail(EMAIL);
         verify(userValidationRepository).existsByEmail(EMAIL);
         verify(userAppFactory).createUserFromCmd(command);
         verify(userMutationRepository).save(factoryUser);
         verifyNoMoreInteractions(userValidationRepository, userAppFactory, userMutationRepository);
      }
   }

   @Nested
   @DisplayName("Email validation conflicts")
   class ValidationConflictTests {

      @Test
      @DisplayName("rejects a deactivated account before checking for any other existing account")
      void create_whenEmailBelongsToDeactivatedAccount_throwsNoActiveException() {
         given(userValidationRepository.existsAndIsDeactivatedByEmail(EMAIL)).willReturn(true);

         final NoActiveException exception = assertThrows(
            NoActiveException.class,
            () -> service.create(command));

         assertTrue(exception.getMessage().contains(EMAIL));
         verify(userValidationRepository).existsAndIsDeactivatedByEmail(EMAIL);
         verify(userValidationRepository, never()).existsByEmail(anyString());
         verifyNoMoreInteractions(userValidationRepository);
         verifyNoInteractions(userAppFactory, userMutationRepository);
      }

      @Test
      @DisplayName("rejects an active duplicate email")
      void create_whenEmailAlreadyExists_throwsAlreadyExistsException() {
         given(userValidationRepository.existsAndIsDeactivatedByEmail(EMAIL)).willReturn(false);
         given(userValidationRepository.existsByEmail(EMAIL)).willReturn(true);

         final AlreadyExistsException exception = assertThrows(
            AlreadyExistsException.class,
            () -> service.create(command));

         assertTrue(exception.getMessage().contains(EMAIL));
         verify(userValidationRepository).existsAndIsDeactivatedByEmail(EMAIL);
         verify(userValidationRepository).existsByEmail(EMAIL);
         verifyNoMoreInteractions(userValidationRepository);
         verifyNoInteractions(userAppFactory, userMutationRepository);
      }

      @Test
      @DisplayName("stops at the deactivated check and never queries the active-duplicate check")
      void create_whenDeactivated_shortCircuitsBeforeExistingCheck() {
         given(userValidationRepository.existsAndIsDeactivatedByEmail(EMAIL)).willReturn(true);

         assertThrows(NoActiveException.class, () -> service.create(command));

         verify(userValidationRepository).existsAndIsDeactivatedByEmail(EMAIL);
         verify(userValidationRepository, never()).existsByEmail(anyString());
         verifyNoMoreInteractions(userValidationRepository);
         verifyNoInteractions(userAppFactory, userMutationRepository);
      }
   }

   @Nested
   @DisplayName("Repository failure propagation")
   class FailurePropagationTests {

      @Test
      @DisplayName("propagates an exception raised while saving without creating a second user")
      void create_whenSaveFails_propagatesException() {
         final User factoryUser = User.builder().email(EMAIL).build();
         final IllegalStateException failure = new IllegalStateException("database unavailable");

         given(userValidationRepository.existsAndIsDeactivatedByEmail(anyString())).willReturn(false);
         given(userValidationRepository.existsByEmail(anyString())).willReturn(false);
         given(userAppFactory.createUserFromCmd(any(UserCreateCommand.class))).willReturn(factoryUser);
         given(userMutationRepository.save(factoryUser)).willThrow(failure);

         final IllegalStateException thrown = assertThrows(
            IllegalStateException.class,
            () -> service.create(command));

         assertSame(failure, thrown);
         verify(userMutationRepository).save(factoryUser);
         verifyNoMoreInteractions(userMutationRepository);
      }
   }
}
