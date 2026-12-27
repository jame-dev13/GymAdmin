package com.jame.dev.gymApp.features.user.infrastructure.persistence;

import com.jame.dev.gymApp.features.customer.domain.model.CustomerEntity;
import com.jame.dev.gymApp.features.user.domain.model.User;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Optional;
import java.util.UUID;

@Mapper(
   componentModel = "spring",
   uses = {RolePersistenceMapper.class},
   injectionStrategy = InjectionStrategy.CONSTRUCTOR
)
public interface UserPersistenceMapper {

   @Mapping(target = "customerId", expression = "java(mapCustomerId(entity))")
   User toDomain(UserEntity entity);

   @Mapping(target = "customerEntity", ignore = true)
   UserEntity toEntity(User user);

   default UUID mapCustomerId(UserEntity entity) {
      return Optional.ofNullable(entity)
         .map(UserEntity::getCustomerEntity)
         .map(CustomerEntity::getId)
         .orElse(null);
   }
}
