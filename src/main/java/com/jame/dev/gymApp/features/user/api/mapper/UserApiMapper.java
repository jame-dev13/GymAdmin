package com.jame.dev.gymApp.features.user.api.mapper;

import com.jame.dev.gymApp.application.dto.PageDto;
import com.jame.dev.gymApp.features.user.api.response.UserResponse;
import com.jame.dev.gymApp.features.user.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Objects;

@Mapper(componentModel = "spring")
public interface UserApiMapper {

   @Mapping(target = "isCustomer", expression = "java(mapIsCustomer(user))")
   UserResponse toResponse(User user);

   default Page<UserResponse> toResponsePage(PageDto<User> pageDto, Pageable pageable) {
      final var content = pageDto.content().stream().map(this::toResponse).toList();
      return new PageImpl<>(content, pageable, pageDto.totalElements());
   }

   default boolean mapIsCustomer(User user) {
      return Objects.nonNull(user.getCustomerId());
   }
}
