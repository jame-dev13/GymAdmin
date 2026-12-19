package com.jame.dev.gymApp.features.payments.domain.repository;

import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionEntity;

import java.util.UUID;

public interface PaymentMutationRepository {

   void save(final Payment payment, final SubscriptionEntity subscription);

    void save(final Payment payment);

    void deleteById(UUID id);
}
