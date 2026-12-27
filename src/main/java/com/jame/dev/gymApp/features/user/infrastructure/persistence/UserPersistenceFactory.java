package com.jame.dev.gymApp.features.user.infrastructure.persistence;

import com.jame.dev.gymApp.features.user.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserPersistenceFactory {

   private final UserPersistenceMapper userPersistenceMapper;
   private final RoleRepository roleRepository;

   public UserEntity createEntityFrom(final User user) {
      if (user == null) return null;

      final UserEntity entity = userPersistenceMapper.toEntity(user);
      final Set<RoleEntity> roles = user.getRoles() == null
         ? Set.of()
         : user.getRoles().stream()
            .map(roleRepository::getReferenceByRole)
            .collect(Collectors.toSet());
      entity.setRoles(roles);
      return entity;
   }

   public User createDomainFrom(final UserEntity entity) {
      return userPersistenceMapper.toDomain(entity);
   }
}
