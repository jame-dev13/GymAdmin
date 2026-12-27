package com.jame.dev.gymApp.user.repository;

import com.jame.dev.gymApp.features.user.infrastructure.adapter.UserValidationJpaRepositoryAdapter;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("Repository adapter: UserValidationJpaRepositoryAdapter")
class UserValidationJpaRepositoryAdapterTest {

   private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
   private static final String EMAIL = "john@mail.com";

   @Mock
   private UserRepository userRepository;

   @InjectMocks
   private UserValidationJpaRepositoryAdapter adapter;

   @ParameterizedTest(name = "existsByEmail returns {0}")
   @ValueSource(booleans = {true, false})
   @DisplayName("existsByEmail delegates to the JPA repository")
   void existsByEmail_delegatesToRepository(final boolean expected) {
      given(userRepository.existsByEmail(EMAIL)).willReturn(expected);

      final boolean result = adapter.existsByEmail(EMAIL);

      assertEquals(expected, result);
      verify(userRepository).existsByEmail(EMAIL);
      verifyNoMoreInteractions(userRepository);
   }

   @ParameterizedTest(name = "existsAndIsDeactivatedByEmail returns {0}")
   @ValueSource(booleans = {true, false})
   @DisplayName("existsAndIsDeactivatedByEmail delegates to the JPA repository")
   void existsAndIsDeactivatedByEmail_delegatesToRepository(final boolean expected) {
      given(userRepository.existsAndIsDeactivatedByEmail(EMAIL)).willReturn(expected);

      final boolean result = adapter.existsAndIsDeactivatedByEmail(EMAIL);

      assertEquals(expected, result);
      verify(userRepository).existsAndIsDeactivatedByEmail(EMAIL);
      verifyNoMoreInteractions(userRepository);
   }

   @ParameterizedTest(name = "existsByIdAndEmail returns {0}")
   @ValueSource(booleans = {true, false})
   @DisplayName("existsByIdAndEmail delegates both id and email to the JPA repository")
   void existsByIdAndEmail_delegatesToRepository(final boolean expected) {
      given(userRepository.existsByIdAndEmail(USER_ID, EMAIL)).willReturn(expected);

      final boolean result = adapter.existsByIdAndEmail(USER_ID, EMAIL);

      assertEquals(expected, result);
      verify(userRepository).existsByIdAndEmail(USER_ID, EMAIL);
      verifyNoMoreInteractions(userRepository);
   }

   @ParameterizedTest(name = "existsByIdAndNotActive returns {0}")
   @ValueSource(booleans = {true, false})
   @DisplayName("existsByIdAndNotActive maps to existsByIdAndActiveFalse in the JPA repository")
   void existsByIdAndNotActive_mapsToExistsByIdAndActiveFalse(final boolean expected) {
      given(userRepository.existsByIdAndActiveFalse(USER_ID)).willReturn(expected);

      final boolean result = adapter.existsByIdAndNotActive(USER_ID);

      assertEquals(expected, result);
      verify(userRepository).existsByIdAndActiveFalse(USER_ID);
      verifyNoMoreInteractions(userRepository);
   }
}
