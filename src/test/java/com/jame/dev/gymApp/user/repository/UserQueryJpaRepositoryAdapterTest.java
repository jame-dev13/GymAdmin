package com.jame.dev.gymApp.user.repository;

import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import com.jame.dev.gymApp.features.user.api.response.UserMinimalInfoResponse;
import com.jame.dev.gymApp.features.user.domain.model.Role;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.infrastructure.adapter.UserQueryJpaRepositoryAdapter;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserPersistenceMapper;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("Repository adapter: UserQueryJpaRepositoryAdapter")
class UserQueryJpaRepositoryAdapterTest {

   private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
   private static final String EMAIL = "john@mail.com";
   private static final Pageable PAGEABLE = PageRequest.of(0, 10);

   @Mock
   private UserRepository userRepository;

   @Mock
   private UserPersistenceMapper userMapper;

   @InjectMocks
   private UserQueryJpaRepositoryAdapter adapter;

   private UserEntity anEntity() {
      return UserEntity.builder()
         .id(USER_ID)
         .name("John")
         .email(EMAIL)
         .provider(AuthProvider.LOCAL)
         .roles(Set.of())
         .build();
   }

   private User aDomainUser() {
      return User.builder()
         .id(USER_ID)
         .name("John")
         .email(EMAIL)
         .provider(AuthProvider.LOCAL)
         .roles(Set.of(Role.USER))
         .build();
   }

   @Nested
   @DisplayName("findAll(pageable, specification)")
   class FindAllTests {

      @Test
      @DisplayName("REGRESSION: forwards both specification and pageable to the JPA repository")
      void findAll_passesSpecificationAndPageable_andMapsEntitiesToDomain() {
         final Specification<UserEntity> specification = (root, query, cb) -> cb.conjunction();
         final UserEntity entity = anEntity();
         final User domain = aDomainUser();
         final Page<UserEntity> entityPage = new PageImpl<>(List.of(entity), PAGEABLE, 1);

         given(userRepository.findAll(specification, PAGEABLE)).willReturn(entityPage);
         given(userMapper.toDomain(entity)).willReturn(domain);

         final Page<User> result = adapter.findAll(PAGEABLE, specification);

         assertEquals(List.of(domain), result.getContent());
         assertEquals(1, result.getTotalElements());
         assertEquals(0, result.getNumber());
         assertEquals(10, result.getSize());
         verify(userRepository).findAll(specification, PAGEABLE);
         verify(userMapper).toDomain(entity);
         verifyNoMoreInteractions(userRepository, userMapper);
      }

      @Test
      @DisplayName("returns an empty domain page without mapping any entity")
      void findAll_whenRepositoryReturnsEmpty_mapsNothing() {
         final Specification<UserEntity> specification = (root, query, cb) -> cb.conjunction();
         final Page<UserEntity> emptyPage = new PageImpl<>(List.of(), PAGEABLE, 0);

         given(userRepository.findAll(specification, PAGEABLE)).willReturn(emptyPage);

         final Page<User> result = adapter.findAll(PAGEABLE, specification);

         assertTrue(result.isEmpty());
         assertEquals(0, result.getTotalElements());
         verify(userRepository).findAll(specification, PAGEABLE);
         verify(userMapper, never()).toDomain(any());
         verifyNoMoreInteractions(userRepository, userMapper);
      }
   }

   @Nested
   @DisplayName("findAllDeactivated(pageable, search)")
   class FindAllDeactivatedTests {

      @Test
      @DisplayName("forwards search before pageable, matching the JPA query parameter order")
      void findAllDeactivated_delegatesToRepositoryInactivesQuery() {
         final UserMinimalInfoResponse minimal = new UserMinimalInfoResponse(USER_ID, "John", EMAIL);
         final Page<UserMinimalInfoResponse> repositoryPage = new PageImpl<>(List.of(minimal), PAGEABLE, 1);

         given(userRepository.findAllInactives("john", PAGEABLE)).willReturn(repositoryPage);

         final Page<UserMinimalInfoResponse> result = adapter.findAllDeactivated(PAGEABLE, "john");

         assertSame(repositoryPage, result);
         assertEquals(List.of(minimal), result.getContent());
         verify(userRepository).findAllInactives("john", PAGEABLE);
         verifyNoMoreInteractions(userRepository, userMapper);
      }
   }

   @Nested
   @DisplayName("Single-user lookups")
   class LookupTests {

      @Test
      @DisplayName("findById maps a present entity to the domain model")
      void findById_whenPresent_mapsToDomain() {
         final UserEntity entity = anEntity();
         final User domain = aDomainUser();

         given(userRepository.findById(USER_ID)).willReturn(Optional.of(entity));
         given(userMapper.toDomain(entity)).willReturn(domain);

         final Optional<User> result = adapter.findById(USER_ID);

         assertTrue(result.isPresent());
         assertSame(domain, result.get());
         verify(userRepository).findById(USER_ID);
         verify(userMapper).toDomain(entity);
         verifyNoMoreInteractions(userRepository, userMapper);
      }

      @Test
      @DisplayName("findById returns empty without invoking the mapper when absent")
      void findById_whenAbsent_returnsEmpty() {
         given(userRepository.findById(USER_ID)).willReturn(Optional.empty());

         final Optional<User> result = adapter.findById(USER_ID);

         assertTrue(result.isEmpty());
         verify(userRepository).findById(USER_ID);
         verifyNoInteractions(userMapper);
      }

      @Test
      @DisplayName("findByEmail maps a present entity to the domain model")
      void findByEmail_whenPresent_mapsToDomain() {
         final UserEntity entity = anEntity();
         final User domain = aDomainUser();

         given(userRepository.findByEmail(EMAIL)).willReturn(Optional.of(entity));
         given(userMapper.toDomain(entity)).willReturn(domain);

         final Optional<User> result = adapter.findByEmail(EMAIL);

         assertTrue(result.isPresent());
         assertSame(domain, result.get());
         verify(userRepository).findByEmail(EMAIL);
         verify(userMapper).toDomain(entity);
         verifyNoMoreInteractions(userRepository, userMapper);
      }

      @Test
      @DisplayName("findByEmail returns empty without invoking the mapper when absent")
      void findByEmail_whenAbsent_returnsEmpty() {
         given(userRepository.findByEmail(EMAIL)).willReturn(Optional.empty());

         final Optional<User> result = adapter.findByEmail(EMAIL);

         assertTrue(result.isEmpty());
         verify(userRepository).findByEmail(EMAIL);
         verifyNoInteractions(userMapper);
      }

      @Test
      @DisplayName("findDeactivatedById maps a present entity to the domain model")
      void findDeactivatedById_whenPresent_mapsToDomain() {
         final UserEntity entity = anEntity();
         final User domain = aDomainUser();

         given(userRepository.findDeactivatedById(USER_ID)).willReturn(Optional.of(entity));
         given(userMapper.toDomain(entity)).willReturn(domain);

         final Optional<User> result = adapter.findDeactivatedById(USER_ID);

         assertTrue(result.isPresent());
         assertSame(domain, result.get());
         verify(userRepository).findDeactivatedById(USER_ID);
         verify(userMapper).toDomain(entity);
         verifyNoMoreInteractions(userRepository, userMapper);
      }

      @Test
      @DisplayName("findDeactivatedById returns empty without invoking the mapper when absent")
      void findDeactivatedById_whenAbsent_returnsEmpty() {
         given(userRepository.findDeactivatedById(USER_ID)).willReturn(Optional.empty());

         final Optional<User> result = adapter.findDeactivatedById(USER_ID);

         assertTrue(result.isEmpty());
         verify(userRepository).findDeactivatedById(USER_ID);
         verifyNoInteractions(userMapper);
      }
   }
}
