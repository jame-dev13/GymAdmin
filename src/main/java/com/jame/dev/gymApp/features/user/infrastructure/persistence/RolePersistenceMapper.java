package com.jame.dev.gymApp.features.user.infrastructure.persistence;

import com.jame.dev.gymApp.features.user.domain.model.Role;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RolePersistenceMapper {

   default Role toDomain(RoleEntity entity) {
      if (entity == null) return null;
      return entity.getRole();
   }

   default RoleEntity toEntity(Role role) {
      if (role == null) return null;
      return RoleEntity.builder()
         .role(role)
         .build();
   }
}
