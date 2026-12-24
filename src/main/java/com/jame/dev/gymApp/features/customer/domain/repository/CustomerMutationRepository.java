package com.jame.dev.gymApp.features.customer.domain.repository;

import com.jame.dev.gymApp.features.customer.domain.model.CustomerEntity;

import java.util.UUID;

public interface CustomerMutationRepository {

   CustomerEntity save(final CustomerEntity customerEntity);

   CustomerEntity recoverByUserEmail(final String email);

   void deleteById(final UUID id);

   void hardDeleteById(final UUID id);

   void activateCustomerById(UUID userId);
}
