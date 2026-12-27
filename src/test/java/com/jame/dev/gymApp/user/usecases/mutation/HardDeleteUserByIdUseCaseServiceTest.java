package com.jame.dev.gymApp.user.usecases.mutation;

import com.jame.dev.gymApp.features.user.application.service.mutation.HardDeleteUserByIdUseCaseService;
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
@DisplayName("UseCase: HardDeleteUserByIdUseCaseService")
class HardDeleteUserByIdUseCaseServiceTest {

   private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

   @Mock
   private UserMutationRepository userMutationRepository;

   @InjectMocks
   private HardDeleteUserByIdUseCaseService service;

   @Test
   @DisplayName("delegates the hard delete to the repository with the exact user id")
   void hardDeleteById_delegatesToRepositoryHardDelete() {
      service.hardDeleteById(USER_ID);

      verify(userMutationRepository).hardDeleteById(USER_ID);
      verifyNoMoreInteractions(userMutationRepository);
   }

   @Test
   @DisplayName("propagates repository errors to the caller")
   void hardDeleteById_whenRepositoryFails_propagatesException() {
      final IllegalStateException failure = new IllegalStateException("delete failed");
      willThrow(failure).given(userMutationRepository).hardDeleteById(USER_ID);

      final IllegalStateException thrown = assertThrows(
         IllegalStateException.class,
         () -> service.hardDeleteById(USER_ID));

      assertSame(failure, thrown);
      verify(userMutationRepository).hardDeleteById(USER_ID);
      verifyNoMoreInteractions(userMutationRepository);
   }
}
