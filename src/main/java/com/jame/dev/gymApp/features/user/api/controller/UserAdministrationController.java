package com.jame.dev.gymApp.features.user.api.controller;

import com.jame.dev.gymApp.application.dto.PageDto;
import com.jame.dev.gymApp.features.auth.infrastructure.annotation.PublishVerifyAndNotifyUser;
import com.jame.dev.gymApp.features.user.api.mapper.UserApiMapper;
import com.jame.dev.gymApp.features.user.api.request.UserRequest;
import com.jame.dev.gymApp.features.user.api.request.UserUpdateRequest;
import com.jame.dev.gymApp.features.user.api.response.UserMinimalInfoResponse;
import com.jame.dev.gymApp.features.user.api.response.UserResponse;
import com.jame.dev.gymApp.features.user.application.command.UserCommandFactory;
import com.jame.dev.gymApp.features.user.application.usecases.mutation.*;
import com.jame.dev.gymApp.features.user.application.usecases.query.GetByIdUserUC;
import com.jame.dev.gymApp.features.user.application.usecases.query.GetPageUserUC;
import com.jame.dev.gymApp.features.user.domain.model.User;
import com.jame.dev.gymApp.infrastructure.annotation.NotNullObject;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/app/v1/administration/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserAdministrationController {
   GetPageUserUC getPageUserUC;
   GetByIdUserUC getByIdUserUC;
   CreateUserUC createUserUseCase;
   UpdateUserUc updateUserUseCase;
   ReActivateUserByIdUC reActivateUserByIdUC;
   SoftDeleteUserByIdUC softDeleteUserByIdUC;
   HardDeleteUserByIdUC hardDeleteUserByIdUseCase;
   UserApiMapper userApiMapper;
   UserCommandFactory userCommandFactory;

   @GetMapping
   public ResponseEntity<Page<UserResponse>> getUsersPage(
      @PageableDefault(
         sort = "created",
         direction = Sort.Direction.DESC
      ) final Pageable pageable,
      @RequestParam(required = false, name = "search") String search) {
      final PageDto<User> pageDto = getPageUserUC.getPage(pageable, search);
      final Page<UserResponse> body = userApiMapper.toResponsePage(pageDto, pageable);
      return ResponseEntity.ok(body);
   }

   @GetMapping("/inactive")
   public ResponseEntity<Page<UserMinimalInfoResponse>> getInactivePage(
      @PageableDefault(
         sort = "id",
         direction = Sort.Direction.DESC
      ) Pageable pageable,
      @RequestParam(required = false, name = "search") String search
   ) {
      final PageDto<UserMinimalInfoResponse> pageDto = getPageUserUC.getInactivePage(pageable, search);
      final Page<UserMinimalInfoResponse> page = new PageImpl<>(pageDto.content(), pageable, pageDto.totalElements());
      return ResponseEntity.ok(page);
   }

   @GetMapping("/{id}")
   public ResponseEntity<UserResponse> getUser(
      @PathVariable("id") final UUID id) {
      final var user = getByIdUserUC.getById(id);
      return ResponseEntity.ok(userApiMapper.toResponse(user));
   }

   @PostMapping
   @PublishVerifyAndNotifyUser
   public ResponseEntity<UserResponse> postUser(
      @RequestBody @Valid
      @NotNullObject final UserRequest userRequest) {
      final UUID id = createUserUseCase.create(userCommandFactory.createFromRequest(userRequest));
      final URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
         .path("/{id}")
         .buildAndExpand(id.toString())
         .toUri();
      return ResponseEntity.created(uri)
         .build();
   }

   @PutMapping("/{id}")
   public ResponseEntity<UserResponse> updateUser(
      @PathVariable("id") final UUID id,
      @RequestBody
      @Valid
      @NotNullObject final UserUpdateRequest userRequest) {
      final var user = updateUserUseCase.update(userCommandFactory.createFromRequest(id, userRequest));
      return ResponseEntity.ok(userApiMapper.toResponse(user));
   }

   @PatchMapping("/{id}/recover")
   public ResponseEntity<Void> recoverUser(
      @PathVariable("id")
      UUID id) {
      reActivateUserByIdUC.reActivateById(id);
      return ResponseEntity.ok().build();
   }

   @DeleteMapping("/{id}")
   public ResponseEntity<Void> deleteUser(
      @PathVariable("id") final UUID id) {
      softDeleteUserByIdUC.softDeleteById(id);
      return ResponseEntity.noContent().build();
   }

   @DeleteMapping("/{id}/hard")
   public ResponseEntity<Void> deleteUserHard(
      @PathVariable("id") final UUID id) {
      hardDeleteUserByIdUseCase.hardDeleteById(id);
      return ResponseEntity.noContent().build();
   }
}
