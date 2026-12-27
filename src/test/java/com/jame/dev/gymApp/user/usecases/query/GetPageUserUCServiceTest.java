package com.jame.dev.gymApp.user.usecases.query;

import com.jame.dev.gymApp.application.dto.PageDto;
import com.jame.dev.gymApp.application.support.mapper.PageMapper;
import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import com.jame.dev.gymApp.features.user.api.response.UserMinimalInfoResponse;
import com.jame.dev.gymApp.features.user.application.service.query.GetPageUserUCService;
import com.jame.dev.gymApp.features.user.domain.model.Role;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.features.user.domain.repository.UserQueryRepository;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import com.jame.dev.gymApp.infrastructure.sort.SortPropertyResolver;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("UseCase: GetPageUserUCService")
class GetPageUserUCServiceTest {

   private static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

   @Mock
   private UserQueryRepository userQueryRepository;

   @Mock
   private SortPropertyResolver userSortApplicationResolver;

   @Mock
   private PageMapper pageMapper;

   @InjectMocks
   private GetPageUserUCService service;

   @Captor
   private ArgumentCaptor<Specification<UserEntity>> specificationCaptor;

   private final Pageable inputPageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "created"));
   private final Pageable resolvedPageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));

   @Nested
   @DisplayName("getPage(pageable, search)")
   class GetPageTests {

      @Test
      @DisplayName("resolves the sortable page, queries with a search specification and maps the page")
      void getPage_resolvesPageableQueriesWithSpecificationAndMapsResult() {
         final User user = User.builder()
            .id(USER_ID)
            .name("John")
            .email("john@mail.com")
            .provider(AuthProvider.LOCAL)
            .roles(java.util.Set.of(Role.USER))
            .build();
         final Page<User> repositoryPage = new PageImpl<>(List.of(user), resolvedPageable, 1);
         final PageDto<User> expectedPage = PageDto.<User>builder()
            .content(List.of(user))
            .page(0)
            .size(10)
            .totalElements(1)
            .sortProperty("createdAt")
            .sortDirection("DESC")
            .build();

         given(userSortApplicationResolver.resolve(inputPageable)).willReturn(resolvedPageable);
         given(userQueryRepository.findAll(eq(resolvedPageable), any(Specification.class)))
            .willReturn(repositoryPage);
         given(pageMapper.toPageDto(repositoryPage)).willReturn(expectedPage);

         final PageDto<User> result = service.getPage(inputPageable, "john");

         assertSame(expectedPage, result);
         assertEquals(List.of(user), result.content());
         verify(userSortApplicationResolver).resolve(inputPageable);
         verify(userQueryRepository).findAll(eq(resolvedPageable), specificationCaptor.capture());
         assertNotNull(specificationCaptor.getValue());
         verify(pageMapper).toPageDto(repositoryPage);
         verifyNoMoreInteractions(userSortApplicationResolver, userQueryRepository, pageMapper);
      }

      @Test
      @DisplayName("still maps an empty repository result and passes the specification through")
      void getPage_whenRepositoryReturnsEmptyPage_mapsEmptyPage() {
         final Page<User> emptyPage = new PageImpl<>(List.of(), resolvedPageable, 0);
         final PageDto<User> expectedPage = PageDto.<User>builder()
            .content(List.of())
            .page(0)
            .size(10)
            .totalElements(0)
            .sortProperty("createdAt")
            .sortDirection("DESC")
            .build();

         given(userSortApplicationResolver.resolve(inputPageable)).willReturn(resolvedPageable);
         given(userQueryRepository.findAll(eq(resolvedPageable), any(Specification.class)))
            .willReturn(emptyPage);
         given(pageMapper.toPageDto(emptyPage)).willReturn(expectedPage);

         final PageDto<User> result = service.getPage(inputPageable, null);

         assertSame(expectedPage, result);
         verify(userQueryRepository).findAll(eq(resolvedPageable), specificationCaptor.capture());
         assertNotNull(specificationCaptor.getValue());
         verify(pageMapper).toPageDto(emptyPage);
         verifyNoMoreInteractions(userSortApplicationResolver, userQueryRepository, pageMapper);
      }
   }

   @Nested
   @DisplayName("getInactivePage(pageable, search)")
   class GetInactivePageTests {

      @Test
      @DisplayName("resolves the sortable page, queries inactive users with search and maps the result")
      void getInactivePage_resolvesPageableQueriesInactiveWithSearchAndMapsResult() {
         final UserMinimalInfoResponse minimal = new UserMinimalInfoResponse(USER_ID, "John", "john@mail.com");
         final Page<UserMinimalInfoResponse> repositoryPage =
            new PageImpl<>(List.of(minimal), resolvedPageable, 1);
         final PageDto<UserMinimalInfoResponse> expectedPage = PageDto.<UserMinimalInfoResponse>builder()
            .content(List.of(minimal))
            .page(0)
            .size(10)
            .totalElements(1)
            .sortProperty("createdAt")
            .sortDirection("DESC")
            .build();

         given(userSortApplicationResolver.resolve(inputPageable)).willReturn(resolvedPageable);
         given(userQueryRepository.findAllDeactivated(resolvedPageable, "john"))
            .willReturn(repositoryPage);
         given(pageMapper.toPageDto(repositoryPage)).willReturn(expectedPage);

         final PageDto<UserMinimalInfoResponse> result = service.getInactivePage(inputPageable, "john");

         assertSame(expectedPage, result);
         verify(userSortApplicationResolver).resolve(inputPageable);
         verify(userQueryRepository).findAllDeactivated(resolvedPageable, "john");
         verify(pageMapper).toPageDto(repositoryPage);
         verifyNoMoreInteractions(userSortApplicationResolver, userQueryRepository, pageMapper);
      }

      @Test
      @DisplayName("forwards a null search unchanged to the repository")
      void getInactivePage_withNullSearch_forwardsNullSearch() {
         final Page<UserMinimalInfoResponse> repositoryPage =
            new PageImpl<>(List.of(), resolvedPageable, 0);
         final PageDto<UserMinimalInfoResponse> expectedPage = PageDto.<UserMinimalInfoResponse>builder()
            .content(List.of())
            .page(0)
            .size(10)
            .totalElements(0)
            .sortProperty("createdAt")
            .sortDirection("DESC")
            .build();

         given(userSortApplicationResolver.resolve(inputPageable)).willReturn(resolvedPageable);
         given(userQueryRepository.findAllDeactivated(resolvedPageable, null)).willReturn(repositoryPage);
         given(pageMapper.toPageDto(repositoryPage)).willReturn(expectedPage);

         final PageDto<UserMinimalInfoResponse> result = service.getInactivePage(inputPageable, null);

         assertSame(expectedPage, result);
         verify(userQueryRepository).findAllDeactivated(resolvedPageable, null);
         verifyNoMoreInteractions(userSortApplicationResolver, userQueryRepository, pageMapper);
      }
   }
}
