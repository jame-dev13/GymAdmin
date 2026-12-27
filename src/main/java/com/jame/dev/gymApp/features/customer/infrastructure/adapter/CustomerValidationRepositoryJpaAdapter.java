package com.jame.dev.gymApp.features.customer.infrastructure.adapter;

import com.jame.dev.gymApp.features.customer.domain.repository.CustomerValidationRepository;
import com.jame.dev.gymApp.features.customer.infrastructure.persistence.CustomerRepository;
import com.jame.dev.gymApp.features.user.infrastructure.persistence.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CustomerValidationRepositoryJpaAdapter implements CustomerValidationRepository {
   private final CustomerRepository customerRepository;

   @Override
   public boolean existsByUser(UserEntity userEntity) {
      return customerRepository.existsByUser(userEntity);
   }

   @Override
   public boolean existByIdAndActiveFalse(UUID id) {
      return customerRepository.existsByIdAndActiveFalse(id);
   }

   @Override
   public boolean existsByIdAndUserEmail(UUID id, String email) {
      return customerRepository.existsByIdAndUser_Email(id, email);
   }

   @Override
   public boolean existsByUserEmail(String userEmail) {
      return customerRepository.existsByUser_Email(userEmail);
   }

   @Override
   public boolean existsById(UUID id) {
      return customerRepository.existsById(id);
   }
}
