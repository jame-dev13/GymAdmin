package com.jame.dev.gymApp.features.subscription.infrastructure.adapter;

import com.jame.dev.gymApp.features.customer.domain.model.CustomerEntity;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionStatus;
import com.jame.dev.gymApp.features.subscription.domain.repository.SubscriptionValidationRepository;
import com.jame.dev.gymApp.features.subscription.infrastructure.persistence.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Set;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class SubscriptionValidationJpaRepositoryAdapter implements SubscriptionValidationRepository {
   private final SubscriptionRepository subscriptionRepository;

   @Override
   public boolean existsById(UUID id) {
      return subscriptionRepository.existsById(id);
   }

   @Override
   public boolean existsByCustomerId(UUID customerId) {
      return subscriptionRepository.existsByCustomer_Id(customerId);
   }

   @Override
   public boolean existsByIdAndCustomerEmail(UUID subscriptionId, String email) {
      return subscriptionRepository.existsByIdAndCustomer_User_Email(subscriptionId, email);
   }

   @Override
   public boolean existsByCustomer(CustomerEntity customerEntity) {
      return subscriptionRepository.existsByCustomer(customerEntity);
   }

   @Override
   public boolean existsByCustomerEmail(String username) {
      return subscriptionRepository.existsByCustomer_User_Email(username);
   }

   @Override
   public boolean existsByCustomerEmailAndStatus(String username, SubscriptionStatus status) {
      return subscriptionRepository.existsByCustomer_User_EmailAndStatus(username, status);
   }

   @Override
   public boolean existsByCustomerIdAndStatusIn(UUID customerId, Set<SubscriptionStatus> statuses) {
      return subscriptionRepository.existsByCustomer_IdAndStatusIn(customerId, statuses);
   }
}
