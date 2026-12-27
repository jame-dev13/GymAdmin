package com.jame.dev.gymApp.features.user.infrastructure.specification;

import com.jame.dev.gymApp.features.user.infrastructure.persistence.RoleEntity;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

public final class UserSpecifications {


   public static Specification<UserEntity> hasSearchIn(final String search) {
      return (root, query, cb) -> {
         if (search == null || search.isBlank()) {
            return cb.conjunction();
         }

         final String like = "%" + search.toLowerCase() + "%";

         final Join<UserEntity, RoleEntity> roleJoin = root.join("roles", JoinType.INNER);

         query.distinct(true);

         return cb.or(
            cb.like(cb.lower(root.get("name")), like),
            cb.like(cb.lower(root.get("email")), like),
            cb.equal(cb.upper(roleJoin.get("role").as(String.class)), search.toUpperCase())
         );
      };
   }

   private UserSpecifications() {
   }
}
