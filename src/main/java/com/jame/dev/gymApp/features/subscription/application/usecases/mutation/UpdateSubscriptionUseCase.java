package com.jame.dev.gymApp.features.subscription.application.usecases.mutation;

import com.jame.dev.gymApp.features.subscription.api.request.SubscriptionRequest;
import com.jame.dev.gymApp.features.subscription.api.response.SubscriptionResponse;

import java.util.UUID;

public interface UpdateSubscriptionUseCase {
    SubscriptionResponse update(final UUID id, final SubscriptionRequest request);
}
