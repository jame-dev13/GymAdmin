package com.jame.dev.gymApp.user.repository;

import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import com.jame.dev.gymApp.features.user.domain.model.Role;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.infrastructure.adapter.UserMutationJpaRepositoryAdapter;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserPersistenceFactory;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("Repository adapter: UserMutationJpaRepositoryAdapter")
class UserMutationJpaRepositoryAdapterTest {

   private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

   @Mock
   private UserRepository userRepository;

   @Mock
   private UserPersistenceFactory userPersistenceFactory;

   @InjectMocks
   private UserMutationJpaRepositoryAdapter adapter;

   private User aDomainUser() {
      return User.builder()
         .id(USER_ID)
         .name("John")
         .email("john@mail.com")
         .provider(AuthProvider.LOCAL)
         .roles(Set.of(Role.USER))
         .build();
   }

   @Nested
   @DisplayName("save(user)")
   class SaveTests {

      @Test
      @DisplayName("maps domain to entity, flushes it and maps the saved entity back to domain")
      void save_convertsPersistsAndReturnsSavedDomainUser() {
         final User input = aDomainUser();
         final UserEntity entity = UserEntity.builder().id(USER_ID).email("john@mail.com").build();
         final UserEntity savedEntity = UserEntity.builder().id(USER_ID).email("john@mail.com").build();
         final User savedDomain = aDomainUser();

         given(userPersistenceFactory.createEntityFrom(input)).willReturn(entity);
         given(userRepository.saveAndFlush(entity)).willReturn(savedEntity);
         given(userPersistenceFactory.createDomainFrom(savedEntity)).willReturn(savedDomain);

         final User result = adapter.save(input);

         assertSame(savedDomain, result);
         verify(userPersistenceFactory).createEntityFrom(input);
         verify(userRepository).saveAndFlush(entity);
         verify(userPersistenceFactory).createDomainFrom(savedEntity);
         verifyNoMoreInteractions(userPersistenceFactory, userRepository);
      }

      @Test
      @DisplayName("does not map a saved domain value when saveAndFlush fails")
      void save_whenRepositoryFails_propagatesExceptionAndSkipsDomainMapping() {
         final User input = aDomainUser();
         final UserEntity entity = UserEntity.builder().id(USER_ID).email("john@mail.com").build();
         final IllegalArgumentException failure = new IllegalArgumentException("unique email violation");

         given(userPersistenceFactory.createEntityFrom(input)).willReturn(entity);
         willThrow(failure).given(userRepository).saveAndFlush(entity);

         final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> adapter.save(input));

         assertSame(failure, thrown);
         verify(userPersistenceFactory).createEntityFrom(input);
         verify(userRepository).saveAndFlush(entity);
         verify(userPersistenceFactory, never()).createDomainFrom(any());
         verifyNoMoreInteractions(userPersistenceFactory, userRepository);
      }
   }

   @Nested
   @DisplayName("Deletion and recovery delegation")
   class DelegationTests {

      @Test
      @DisplayName("deleteById delegates the soft delete to the JPA repository")
      void deleteById_delegatesToRepositoryDeleteById() {
         adapter.deleteById(USER_ID);

         verify(userRepository).deleteById(USER_ID);
         verifyNoMoreInteractions(userRepository, userPersistenceFactory);
      }

      @Test
      @DisplayName("hardDeleteById delegates to the repository hardDelete query")
      void hardDeleteById_delegatesToRepositoryHardDelete() {
         adapter.hardDeleteById(USER_ID);

         verify(userRepository).hardDelete(USER_ID);
         verifyNoMoreInteractions(userRepository, userPersistenceFactory);
      }

      @Test
      @DisplayName("recoverById delegates to the repository recoverById query")
      void recoverById_delegatesToRepositoryRecoverById() {
         adapter.recoverById(USER_ID);

         verify(userRepository).recoverById(USER_ID);
         verifyNoMoreInteractions(userRepository, userPersistenceFactory);
      }
   }
}
