package com.jame.dev.gymApp.features.subscription.domain.repository;

import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionEntity;

import java.util.UUID;

public interface SubscriptionMutationRepository {

   SubscriptionEntity save(final SubscriptionEntity subscriptionEntity);

   void deleteById(UUID id);

   void deleteByCustomerEmail(final String email);

}
