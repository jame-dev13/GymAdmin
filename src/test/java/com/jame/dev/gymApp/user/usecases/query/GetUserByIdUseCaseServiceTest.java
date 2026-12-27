package com.jame.dev.gymApp.user.usecases.query;

import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import com.jame.dev.gymApp.features.user.application.service.query.GetUserByIdUCService;
import com.jame.dev.gymApp.features.user.domain.exception.UserNotFoundException;
import com.jame.dev.gymApp.features.user.domain.model.Role;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.domain.repository.UserQueryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("UseCase: GetUserByIdUCService")
class GetUserByIdUseCaseServiceTest {

   private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

   @Mock
   private UserQueryRepository userQueryRepository;

   @InjectMocks
   private GetUserByIdUCService service;

   private User aUser() {
      return User.builder()
         .id(USER_ID)
         .name("John")
         .email("john@mail.com")
         .provider(AuthProvider.LOCAL)
         .roles(Set.of(Role.USER))
         .build();
   }

   @Test
   @DisplayName("returns the domain user when the id exists")
   void getById_whenUserExists_returnsDomainUser() {
      final User user = aUser();
      given(userQueryRepository.findById(USER_ID)).willReturn(Optional.of(user));

      final User result = service.getById(USER_ID);

      assertSame(user, result);
      verify(userQueryRepository).findById(USER_ID);
      verifyNoMoreInteractions(userQueryRepository);
   }

   @Test
   @DisplayName("throws UserNotFoundException with the id when no user matches")
   void getById_whenUserDoesNotExist_throwsUserNotFoundException() {
      given(userQueryRepository.findById(USER_ID)).willReturn(Optional.empty());

      final UserNotFoundException exception = assertThrows(
         UserNotFoundException.class,
         () -> service.getById(USER_ID));

      assertTrue(exception.getMessage().contains(USER_ID.toString()));
      verify(userQueryRepository).findById(USER_ID);
      verifyNoMoreInteractions(userQueryRepository);
   }
}
