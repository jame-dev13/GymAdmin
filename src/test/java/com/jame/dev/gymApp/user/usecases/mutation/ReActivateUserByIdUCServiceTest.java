package com.jame.dev.gymApp.user.usecases.mutation;

import com.jame.dev.gymApp.features.user.application.service.mutation.ReActivateUserByIdUCService;
import com.jame.dev.gymApp.features.user.domain.repository.UserMutationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("UseCase: ReActivateUserByIdUCService")
class ReActivateUserByIdUCServiceTest {

   private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

   @Mock
   private UserMutationRepository userMutationRepository;

   @InjectMocks
   private ReActivateUserByIdUCService service;

   @Test
   @DisplayName("delegates the recovery to the repository with the exact user id")
   void reActivateById_delegatesToRepositoryRecoverById() {
      service.reActivateById(USER_ID);

      verify(userMutationRepository).recoverById(USER_ID);
      verifyNoMoreInteractions(userMutationRepository);
   }

   @Test
   @DisplayName("propagates repository errors to the caller")
   void reActivateById_whenRepositoryFails_propagatesException() {
      final IllegalStateException failure = new IllegalStateException("recover failed");
      willThrow(failure).given(userMutationRepository).recoverById(USER_ID);

      final IllegalStateException thrown = assertThrows(
         IllegalStateException.class,
         () -> service.reActivateById(USER_ID));

      assertSame(failure, thrown);
      verify(userMutationRepository).recoverById(USER_ID);
      verifyNoMoreInteractions(userMutationRepository);
   }
}
