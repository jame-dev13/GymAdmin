package com.jame.dev.gymApp.user.controller;

import com.jame.dev.gymApp.application.dto.PageDto;
import com.jame.dev.gymApp.domain.exception.NoActiveException;
import com.jame.dev.gymApp.domain.exception.UnrelatedDataAccessException;
import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import com.jame.dev.gymApp.features.auth.domain.exception.AlreadyExistsException;
import com.jame.dev.gymApp.features.auth.infrastructure.security.CustomAuthorizationFilter;
import com.jame.dev.gymApp.features.user.api.controller.UserAdministrationController;
import com.jame.dev.gymApp.features.user.api.mapper.UserApiMapper;
import com.jame.dev.gymApp.features.user.api.request.UserRequest;
import com.jame.dev.gymApp.features.user.api.request.UserUpdateRequest;
import com.jame.dev.gymApp.features.user.api.response.UserMinimalInfoResponse;
import com.jame.dev.gymApp.features.user.api.response.UserResponse;
import com.jame.dev.gymApp.features.user.application.command.UserCommandFactory;
import com.jame.dev.gymApp.features.user.application.command.UserCreateCommand;
import com.jame.dev.gymApp.features.user.application.command.UserUpdateCommand;
import com.jame.dev.gymApp.features.user.application.usecases.mutation.CreateUserUC;
import com.jame.dev.gymApp.features.user.application.usecases.mutation.HardDeleteUserByIdUC;
import com.jame.dev.gymApp.features.user.application.usecases.mutation.ReActivateUserByIdUC;
import com.jame.dev.gymApp.features.user.application.usecases.mutation.SoftDeleteUserByIdUC;
import com.jame.dev.gymApp.features.user.application.usecases.mutation.UpdateUserUc;
import com.jame.dev.gymApp.features.user.application.usecases.query.GetByIdUserUC;
import com.jame.dev.gymApp.features.user.application.usecases.query.GetPageUserUC;
import com.jame.dev.gymApp.features.user.domain.exception.UserNotFoundException;
import com.jame.dev.gymApp.features.user.domain.model.Role;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.presentation.exception.GlobalExceptionHandler;
import config.TestConfig;
import config.TestValidationConfig;
import config.UserTestDataSource;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
   controllers = UserAdministrationController.class,
   excludeFilters = {
      @ComponentScan.Filter(
         type = FilterType.ASSIGNABLE_TYPE,
         classes = CustomAuthorizationFilter.class
      )}
)
@AutoConfigureMockMvc(addFilters = false)
@Import({
   GlobalExceptionHandler.class,
   TestValidationConfig.class,
   TestConfig.class
})
@ImportAutoConfiguration({ValidationAutoConfiguration.class})
@FieldDefaults(level = AccessLevel.PRIVATE)
@DisplayName("Controller: UserAdministrationController")
class UserAdministrationControllerTest {

   static final String URI_TEMPLATE = "/app/v1/administration/users";
   static final UUID USER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
   static final UUID CUSTOMER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

   @Autowired
   MockMvc mockMvc;

   @MockitoBean
   GetPageUserUC getPageUserUC;
   @MockitoBean
   GetByIdUserUC getByIdUserUC;
   @MockitoBean
   CreateUserUC createUserUseCase;
   @MockitoBean
   UpdateUserUc updateUserUseCase;
   @MockitoBean
   ReActivateUserByIdUC reActivateUserByIdUC;
   @MockitoBean
   SoftDeleteUserByIdUC softDeleteUserByIdUC;
   @MockitoBean
   HardDeleteUserByIdUC hardDeleteUserByIdUseCase;
   @MockitoBean
   UserApiMapper userApiMapper;
   @MockitoBean
   UserCommandFactory userCommandFactory;
   @MockitoBean
   ApplicationEventPublisher applicationEventPublisher;

   final UserResponse userResponse = new UserResponse(
      USER_ID, "John", "john@mail.com", AuthProvider.LOCAL, Set.of(Role.USER), true, CUSTOMER_ID
   );

   final UserMinimalInfoResponse userMinimalResponse = new UserMinimalInfoResponse(
      USER_ID, "John", "john@mail.com"
   );

   final String createPayload = """
      {
         "name": "user",
         "email": "user@mail.com",
         "password": "password133",
         "authProvider": "LOCAL",
         "roles": ["USER"]
      }
      """;

   final String updatePayload = """
      {
         "name": "updated",
         "email": "user@mail.com",
         "roles": ["ADMIN"]
      }
      """;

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
   @DisplayName("GET /app/v1/administration/users")
   class GetUsersPageTests {

      @Test
      @DisplayName("GET[200] returns the mapped page and applies default sort created DESC")
      void getUsersPage_returnsMappedPageAndDefaultSort() throws Exception {
         final PageDto<User> pageDto = PageDto.<User>builder()
            .content(List.of(aDomainUser()))
            .page(0)
            .size(1)
            .totalElements(1)
            .sortProperty("created")
            .sortDirection("DESC")
            .build();
         final Page<UserResponse> responsePage = new PageImpl<>(
            List.of(userResponse),
            PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "created")),
            1
         );

         given(getPageUserUC.getPage(any(Pageable.class), eq("john"))).willReturn(pageDto);
         given(userApiMapper.toResponsePage(eq(pageDto), any(Pageable.class))).willReturn(responsePage);

         mockMvc.perform(get(URI_TEMPLATE)
               .param("page", "0")
               .param("size", "1")
               .param("search", "john")
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(USER_ID.toString()))
            .andExpect(jsonPath("$.content[0].name").value("John"))
            .andExpect(jsonPath("$.content[0].email").value("john@mail.com"))
            .andExpect(jsonPath("$.content[0].authProvider").value("LOCAL"))
            .andExpect(jsonPath("$.content[0].role[0]").value("USER"))
            .andExpect(jsonPath("$.content[0].isCustomer").value(true))
            .andExpect(jsonPath("$.content[0].customerId").value(CUSTOMER_ID.toString()));

         final ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
         verify(getPageUserUC).getPage(pageableCaptor.capture(), eq("john"));
         final Pageable requestedPageable = pageableCaptor.getValue();
         assertEquals(0, requestedPageable.getPageNumber());
         assertEquals(1, requestedPageable.getPageSize());
         assertEquals(Sort.Direction.DESC, requestedPageable.getSort().getOrderFor("created").getDirection());
         verify(userApiMapper).toResponsePage(eq(pageDto), same(requestedPageable));
         verifyNoMoreInteractions(getPageUserUC, userApiMapper);
      }

      @ParameterizedTest(name = "GET[200] page={0}, size={1} falls back to safe defaults")
      @CsvSource(
         useHeadersInDisplayName = true,
         textBlock = UserTestDataSource.INVALID_USER_PAGINATION,
         nullValues = "NULL")
      @DisplayName("GET[200] coerces invalid pagination values to the documented defaults")
      void getUsersPage_withInvalidPagination_fallsBackToDefaults(
         final String page,
         final String size
      ) throws Exception {
         final PageDto<User> emptyPageDto = PageDto.<User>builder()
            .content(List.of())
            .page(0)
            .size(10)
            .totalElements(0)
            .sortProperty("created")
            .sortDirection("DESC")
            .build();

         given(getPageUserUC.getPage(any(Pageable.class), eq(null))).willReturn(emptyPageDto);
         given(userApiMapper.toResponsePage(eq(emptyPageDto), any(Pageable.class)))
            .willReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

         mockMvc.perform(get(URI_TEMPLATE)
               .param("page", String.valueOf(page))
               .param("size", String.valueOf(size))
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isEmpty());

         final ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
         verify(getPageUserUC).getPage(pageableCaptor.capture(), eq(null));
         final Pageable requestedPageable = pageableCaptor.getValue();
         assertEquals(0, requestedPageable.getPageNumber());
         assertEquals(10, requestedPageable.getPageSize());
         assertEquals(Sort.Direction.DESC, requestedPageable.getSort().getOrderFor("created").getDirection());
         verify(userApiMapper).toResponsePage(eq(emptyPageDto), same(requestedPageable));
         verifyNoMoreInteractions(getPageUserUC, userApiMapper);
      }
   }

   @Nested
   @DisplayName("GET /app/v1/administration/users/inactive")
   class GetInactiveUsersPageTests {

      @Test
      @DisplayName("GET[200] returns the inactive users page with default sort id DESC")
      void getInactiveUsersPage_returnsMappedPageAndDefaultSort() throws Exception {
         final PageDto<UserMinimalInfoResponse> pageDto = PageDto.<UserMinimalInfoResponse>builder()
            .content(List.of(userMinimalResponse))
            .page(0)
            .size(1)
            .totalElements(1)
            .sortProperty("id")
            .sortDirection("DESC")
            .build();

         given(getPageUserUC.getInactivePage(any(Pageable.class), eq("john"))).willReturn(pageDto);

         mockMvc.perform(get(URI_TEMPLATE + "/inactive")
               .param("page", "0")
               .param("size", "1")
               .param("search", "john")
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(USER_ID.toString()))
            .andExpect(jsonPath("$.content[0].name").value("John"))
            .andExpect(jsonPath("$.content[0].email").value("john@mail.com"));

         final ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
         verify(getPageUserUC).getInactivePage(pageableCaptor.capture(), eq("john"));
         final Pageable requestedPageable = pageableCaptor.getValue();
         assertEquals(0, requestedPageable.getPageNumber());
         assertEquals(1, requestedPageable.getPageSize());
         assertEquals(Sort.Direction.DESC, requestedPageable.getSort().getOrderFor("id").getDirection());
         verifyNoMoreInteractions(getPageUserUC);
         verifyNoInteractions(userApiMapper);
      }

      @Test
      @DisplayName("GET[200] returns an empty content array when there are no inactive users")
      void getInactiveUsersPage_whenEmpty_returnsEmptyPage() throws Exception {
         final PageDto<UserMinimalInfoResponse> emptyPageDto = PageDto.<UserMinimalInfoResponse>builder()
            .content(List.of())
            .page(0)
            .size(10)
            .totalElements(0)
            .sortProperty("id")
            .sortDirection("DESC")
            .build();

         given(getPageUserUC.getInactivePage(any(Pageable.class), any())).willReturn(emptyPageDto);

         mockMvc.perform(get(URI_TEMPLATE + "/inactive")
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content").isEmpty());

         verify(getPageUserUC).getInactivePage(any(Pageable.class), eq(null));
         verifyNoMoreInteractions(getPageUserUC);
         verifyNoInteractions(userApiMapper);
      }
   }

   @Nested
   @DisplayName("GET /app/v1/administration/users/{id}")
   class GetUserByIdTests {

      @Test
      @DisplayName("GET[200] returns the mapped user")
      void getUserById_whenFound_returnsMappedUser() throws Exception {
         final User user = aDomainUser();
         given(getByIdUserUC.getById(USER_ID)).willReturn(user);
         given(userApiMapper.toResponse(user)).willReturn(userResponse);

         mockMvc.perform(get(URI_TEMPLATE + "/" + USER_ID)
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(USER_ID.toString()))
            .andExpect(jsonPath("$.name").value("John"))
            .andExpect(jsonPath("$.email").value("john@mail.com"))
            .andExpect(jsonPath("$.authProvider").value("LOCAL"))
            .andExpect(jsonPath("$.role[0]").value("USER"));

         verify(getByIdUserUC).getById(USER_ID);
         verify(userApiMapper).toResponse(user);
         verifyNoMoreInteractions(getByIdUserUC, userApiMapper);
      }

      @Test
      @DisplayName("GET[404] returns not found when the user does not exist")
      void getUserById_whenMissing_returnsNotFound() throws Exception {
         given(getByIdUserUC.getById(USER_ID))
            .willThrow(new UserNotFoundException("User with: '" + USER_ID + "' not found."));

         mockMvc.perform(get(URI_TEMPLATE + "/" + USER_ID)
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.code").value("NOT_FOUND_OPERATION"));

         verify(getByIdUserUC).getById(USER_ID);
         verifyNoMoreInteractions(getByIdUserUC);
         verifyNoInteractions(userApiMapper);
      }

      @ParameterizedTest(name = "GET[400] id={0} -> {1}")
      @CsvSource(
         useHeadersInDisplayName = true,
         textBlock = UserTestDataSource.INVALID_USER_IDS,
         nullValues = "NULL")
      @DisplayName("GET[400] rejects invalid UUID path variables")
      void getUserById_withInvalidId_returnsBadRequest(
         final String value,
         final String expectedCode
      ) throws Exception {
         mockMvc.perform(get(URI_TEMPLATE + "/" + value)
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value(expectedCode));

         verifyNoInteractions(getByIdUserUC, userApiMapper);
      }
   }

   @Nested
   @DisplayName("POST /app/v1/administration/users")
   class CreateUserTests {

      @Test
      @DisplayName("POST[201] creates the user and returns the Location header with the new id")
      void postUser_whenValid_returnsCreatedWithLocation() throws Exception {
         final UserCreateCommand command = UserCreateCommand.builder()
            .name("user")
            .email("user@mail.com")
            .password("password133")
            .authProvider(AuthProvider.LOCAL)
            .roles(Set.of(Role.USER))
            .build();

         given(userCommandFactory.createFromRequest(any(UserRequest.class))).willReturn(command);
         given(createUserUseCase.create(command)).willReturn(USER_ID);

         mockMvc.perform(post(URI_TEMPLATE)
               .contentType(MediaType.APPLICATION_JSON)
               .content(createPayload))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location",
               org.hamcrest.Matchers.endsWith(URI_TEMPLATE + "/" + USER_ID)))
            .andExpect(content().string(""));

         final ArgumentCaptor<UserRequest> requestCaptor = ArgumentCaptor.forClass(UserRequest.class);
         verify(userCommandFactory).createFromRequest(requestCaptor.capture());
         final UserRequest request = requestCaptor.getValue();
         assertEquals("user", request.name());
         assertEquals("user@mail.com", request.email());
         assertEquals("password133", request.password());
         assertEquals(AuthProvider.LOCAL, request.authProvider());
         assertEquals(Set.of(Role.USER), request.roles());
         verify(createUserUseCase).create(command);
         verifyNoMoreInteractions(userCommandFactory, createUserUseCase);
         verifyNoInteractions(userApiMapper, applicationEventPublisher);
      }

      @Test
      @DisplayName("POST[409] returns save conflict when the email already exists")
      void postUser_whenEmailAlreadyExists_returnsConflict() throws Exception {
         final UserCreateCommand command = UserCreateCommand.builder().email("user@mail.com").build();
         given(userCommandFactory.createFromRequest(any(UserRequest.class))).willReturn(command);
         given(createUserUseCase.create(command))
            .willThrow(new AlreadyExistsException("There's an existing account linked to 'user@mail.com'."));

         mockMvc.perform(post(URI_TEMPLATE)
               .contentType(MediaType.APPLICATION_JSON)
               .content(createPayload))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.code").value("SAVE_OPERATION"));

         verify(userCommandFactory).createFromRequest(any(UserRequest.class));
         verify(createUserUseCase).create(command);
         verifyNoMoreInteractions(userCommandFactory, createUserUseCase);
         verifyNoInteractions(userApiMapper, applicationEventPublisher);
      }

      @Test
      @DisplayName("POST[409] returns validation conflict when the account is deactivated")
      void postUser_whenAccountDeactivated_returnsConflict() throws Exception {
         final UserCreateCommand command = UserCreateCommand.builder().email("user@mail.com").build();
         given(userCommandFactory.createFromRequest(any(UserRequest.class))).willReturn(command);
         given(createUserUseCase.create(command))
            .willThrow(new NoActiveException("Account linked with 'user@mail.com' is unactive."));

         mockMvc.perform(post(URI_TEMPLATE)
               .contentType(MediaType.APPLICATION_JSON)
               .content(createPayload))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.code").value("VALIDATION_OPERATION"));

         verify(userCommandFactory).createFromRequest(any(UserRequest.class));
         verify(createUserUseCase).create(command);
         verifyNoMoreInteractions(userCommandFactory, createUserUseCase);
         verifyNoInteractions(userApiMapper, applicationEventPublisher);
      }

      @ParameterizedTest(name = "POST[400] email={0} -> {1}")
      @CsvSource(
         useHeadersInDisplayName = true,
         textBlock = UserTestDataSource.INVALID_USER_EMAILS,
         nullValues = "NULL",
         emptyValue = "EMPTY")
      @DisplayName("POST[400] rejects invalid emails inside the payload")
      void postUser_withInvalidEmail_returnsBadRequest(
         final String email,
         final String expectedCode
      ) throws Exception {
         final String invalidPayload = """
            {
               "name": "user",
               "email": "%s",
               "password": "password133",
               "authProvider": "LOCAL",
               "roles": ["USER"]
            }
            """.formatted(email);

         mockMvc.perform(post(URI_TEMPLATE)
               .contentType(MediaType.APPLICATION_JSON)
               .content(invalidPayload))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value(expectedCode));

         verifyNoInteractions(userCommandFactory, createUserUseCase, userApiMapper, applicationEventPublisher);
      }

      @Test
      @DisplayName("POST[400] rejects an empty roles set before reaching the use case")
      void postUser_withEmptyRoles_returnsBadRequest() throws Exception {
         final String invalidPayload = """
            {
               "name": "user",
               "email": "user@mail.com",
               "password": "password133",
               "authProvider": "LOCAL",
               "roles": []
            }
            """;

         mockMvc.perform(post(URI_TEMPLATE)
               .contentType(MediaType.APPLICATION_JSON)
               .content(invalidPayload))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("VALIDATION_OPERATION"));

         verifyNoInteractions(userCommandFactory, createUserUseCase, userApiMapper, applicationEventPublisher);
      }

      @ParameterizedTest(name = "POST[400] body={0} -> {1}")
      @CsvSource(
         useHeadersInDisplayName = true,
         textBlock = UserTestDataSource.INVALID_USER_BODY_FORMATS,
         nullValues = "NULL",
         emptyValue = "EMPTY")
      @DisplayName("POST[400] rejects malformed JSON bodies")
      void postUser_withMalformedBody_returnsBadRequest(
         final String value,
         final String expectedCode
      ) throws Exception {
         mockMvc.perform(post(URI_TEMPLATE)
               .contentType(MediaType.APPLICATION_JSON)
               .content(value))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value(expectedCode));

         verifyNoInteractions(userCommandFactory, createUserUseCase, userApiMapper, applicationEventPublisher);
      }

      @Test
      @DisplayName("POST[400] rejects a missing request body")
      void postUser_withoutBody_returnsBadRequest() throws Exception {
         mockMvc.perform(post(URI_TEMPLATE)
               .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("VALIDATION_OPERATION"));

         verifyNoInteractions(userCommandFactory, createUserUseCase, userApiMapper, applicationEventPublisher);
      }
   }

   @Nested
   @DisplayName("PUT /app/v1/administration/users/{id}")
   class UpdateUserTests {

      @Test
      @DisplayName("PUT[200] updates the user and returns the mapped result")
      void putUser_whenValid_returnsUpdatedUser() throws Exception {
         final UserUpdateCommand command = UserUpdateCommand.builder()
            .userId(USER_ID)
            .name("updated")
            .email("user@mail.com")
            .roles(Set.of(Role.ADMIN))
            .build();
         final User updatedUser = User.builder()
            .id(USER_ID)
            .name("updated")
            .email("user@mail.com")
            .roles(Set.of(Role.ADMIN))
            .build();

         given(userCommandFactory.createFromRequest(eq(USER_ID), any(UserUpdateRequest.class)))
            .willReturn(command);
         given(updateUserUseCase.update(command)).willReturn(updatedUser);
         given(userApiMapper.toResponse(updatedUser)).willReturn(userResponse);

         mockMvc.perform(put(URI_TEMPLATE + "/" + USER_ID)
               .contentType(MediaType.APPLICATION_JSON)
               .content(updatePayload)
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(USER_ID.toString()))
            .andExpect(jsonPath("$.name").value("John"))
            .andExpect(jsonPath("$.email").value("john@mail.com"));

         final ArgumentCaptor<UserUpdateRequest> requestCaptor = ArgumentCaptor.forClass(UserUpdateRequest.class);
         verify(userCommandFactory).createFromRequest(eq(USER_ID), requestCaptor.capture());
         final UserUpdateRequest request = requestCaptor.getValue();
         assertEquals("updated", request.name());
         assertEquals("user@mail.com", request.email());
         assertEquals(Set.of(Role.ADMIN), request.roles());
         verify(updateUserUseCase).update(command);
         verify(userApiMapper).toResponse(updatedUser);
         verifyNoMoreInteractions(userCommandFactory, updateUserUseCase, userApiMapper);
      }

      @Test
      @DisplayName("PUT[404] returns not found when the user does not exist")
      void putUser_whenUserMissing_returnsNotFound() throws Exception {
         final UserUpdateCommand command = UserUpdateCommand.builder().userId(USER_ID).build();
         given(userCommandFactory.createFromRequest(eq(USER_ID), any(UserUpdateRequest.class)))
            .willReturn(command);
         given(updateUserUseCase.update(command))
            .willThrow(new UserNotFoundException("User Not found for id: " + USER_ID));

         mockMvc.perform(put(URI_TEMPLATE + "/" + USER_ID)
               .contentType(MediaType.APPLICATION_JSON)
               .content(updatePayload)
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.code").value("NOT_FOUND_OPERATION"));

         verify(userCommandFactory).createFromRequest(eq(USER_ID), any(UserUpdateRequest.class));
         verify(updateUserUseCase).update(command);
         verifyNoMoreInteractions(userCommandFactory, updateUserUseCase);
         verifyNoInteractions(userApiMapper);
      }

      @Test
      @DisplayName("PUT[403] returns forbidden when the id/email pair edits unrelated data")
      void putUser_whenDataIsUnrelated_returnsForbidden() throws Exception {
         final UserUpdateCommand command = UserUpdateCommand.builder().userId(USER_ID).build();
         given(userCommandFactory.createFromRequest(eq(USER_ID), any(UserUpdateRequest.class)))
            .willReturn(command);
         given(updateUserUseCase.update(command))
            .willThrow(new UnrelatedDataAccessException("Trying to edit unrelated user data."));

         mockMvc.perform(put(URI_TEMPLATE + "/" + USER_ID)
               .contentType(MediaType.APPLICATION_JSON)
               .content(updatePayload)
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403))
            .andExpect(jsonPath("$.code").value("ARGUMENT_OPERATION"));

         verify(userCommandFactory).createFromRequest(eq(USER_ID), any(UserUpdateRequest.class));
         verify(updateUserUseCase).update(command);
         verifyNoMoreInteractions(userCommandFactory, updateUserUseCase);
         verifyNoInteractions(userApiMapper);
      }

      @ParameterizedTest(name = "PUT[400] id={0} -> {1}")
      @CsvSource(
         useHeadersInDisplayName = true,
         textBlock = UserTestDataSource.INVALID_USER_IDS,
         nullValues = "NULL")
      @DisplayName("PUT[400] rejects invalid UUID path variables")
      void putUser_withInvalidId_returnsBadRequest(
         final String value,
         final String expectedCode
      ) throws Exception {
         mockMvc.perform(put(URI_TEMPLATE + "/" + value)
               .contentType(MediaType.APPLICATION_JSON)
               .content(updatePayload)
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value(expectedCode));

         verifyNoInteractions(userCommandFactory, updateUserUseCase, userApiMapper);
      }

      @ParameterizedTest(name = "PUT[400] email={0} -> {1}")
      @CsvSource(
         useHeadersInDisplayName = true,
         textBlock = UserTestDataSource.INVALID_USER_EMAILS,
         nullValues = "NULL",
         emptyValue = "EMPTY")
      @DisplayName("PUT[400] rejects invalid emails inside the payload")
      void putUser_withInvalidEmail_returnsBadRequest(
         final String email,
         final String expectedCode
      ) throws Exception {
         final String invalidPayload = """
            {
               "name": "updated",
               "email": "%s",
               "roles": ["ADMIN"]
            }
            """.formatted(email);

         mockMvc.perform(put(URI_TEMPLATE + "/" + USER_ID)
               .contentType(MediaType.APPLICATION_JSON)
               .content(invalidPayload)
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value(expectedCode));

         verifyNoInteractions(userCommandFactory, updateUserUseCase, userApiMapper);
      }

      @ParameterizedTest(name = "PUT[400] body={0} -> {1}")
      @CsvSource(
         useHeadersInDisplayName = true,
         textBlock = UserTestDataSource.INVALID_USER_BODY_FORMATS,
         nullValues = "NULL",
         emptyValue = "EMPTY")
      @DisplayName("PUT[400] rejects malformed JSON bodies")
      void putUser_withMalformedBody_returnsBadRequest(
         final String value,
         final String expectedCode
      ) throws Exception {
         mockMvc.perform(put(URI_TEMPLATE + "/" + USER_ID)
               .contentType(MediaType.APPLICATION_JSON)
               .content(value))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value(expectedCode));

         verifyNoInteractions(userCommandFactory, updateUserUseCase, userApiMapper);
      }
   }

   @Nested
   @DisplayName("PATCH /app/v1/administration/users/{id}/recover")
   class RecoverUserTests {

      @Test
      @DisplayName("PATCH[200] reactivates the user and returns an empty body")
      void recoverUser_whenValid_returnsOk() throws Exception {
         willDoNothing().given(reActivateUserByIdUC).reActivateById(USER_ID);

         mockMvc.perform(patch(URI_TEMPLATE + "/" + USER_ID + "/recover"))
            .andExpect(status().isOk())
            .andExpect(content().string(""));

         verify(reActivateUserByIdUC).reActivateById(USER_ID);
         verifyNoMoreInteractions(reActivateUserByIdUC);
      }

      @ParameterizedTest(name = "PATCH[400] id={0} -> {1}")
      @CsvSource(
         useHeadersInDisplayName = true,
         textBlock = UserTestDataSource.INVALID_USER_IDS,
         nullValues = "NULL")
      @DisplayName("PATCH[400] rejects invalid UUID path variables")
      void recoverUser_withInvalidId_returnsBadRequest(
         final String value,
         final String expectedCode
      ) throws Exception {
         mockMvc.perform(patch(URI_TEMPLATE + "/" + value + "/recover")
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value(expectedCode));

         verifyNoInteractions(reActivateUserByIdUC);
      }
   }

   @Nested
   @DisplayName("DELETE /app/v1/administration/users/{id}")
   class DeleteUserTests {

      @Test
      @DisplayName("DELETE[204] soft deletes the user and returns no content")
      void deleteUser_whenValid_returnsNoContent() throws Exception {
         willDoNothing().given(softDeleteUserByIdUC).softDeleteById(USER_ID);

         mockMvc.perform(delete(URI_TEMPLATE + "/" + USER_ID))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

         verify(softDeleteUserByIdUC).softDeleteById(USER_ID);
         verifyNoMoreInteractions(softDeleteUserByIdUC);
      }

      @ParameterizedTest(name = "DELETE[400] id={0} -> {1}")
      @CsvSource(
         useHeadersInDisplayName = true,
         textBlock = UserTestDataSource.INVALID_USER_IDS,
         nullValues = "NULL")
      @DisplayName("DELETE[400] rejects invalid UUID path variables")
      void deleteUser_withInvalidId_returnsBadRequest(
         final String value,
         final String expectedCode
      ) throws Exception {
         mockMvc.perform(delete(URI_TEMPLATE + "/" + value)
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value(expectedCode));

         verifyNoInteractions(softDeleteUserByIdUC);
      }

      @Test
      @DisplayName("DELETE[204] hard deletes the user and returns no content")
      void hardDeleteUser_whenValid_returnsNoContent() throws Exception {
         willDoNothing().given(hardDeleteUserByIdUseCase).hardDeleteById(USER_ID);

         mockMvc.perform(delete(URI_TEMPLATE + "/" + USER_ID + "/hard"))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

         verify(hardDeleteUserByIdUseCase).hardDeleteById(USER_ID);
         verifyNoMoreInteractions(hardDeleteUserByIdUseCase);
         verifyNoInteractions(softDeleteUserByIdUC);
      }

      @ParameterizedTest(name = "DELETE[400] id={0}/hard -> {1}")
      @CsvSource(
         useHeadersInDisplayName = true,
         textBlock = UserTestDataSource.INVALID_USER_IDS,
         nullValues = "NULL")
      @DisplayName("DELETE[400] rejects invalid UUID path variables on hard delete")
      void hardDeleteUser_withInvalidId_returnsBadRequest(
         final String value,
         final String expectedCode
      ) throws Exception {
         mockMvc.perform(delete(URI_TEMPLATE + "/" + value + "/hard")
               .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value(expectedCode));

         verifyNoInteractions(hardDeleteUserByIdUseCase, softDeleteUserByIdUC);
      }
   }
}
