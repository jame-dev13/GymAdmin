package com.jame.dev.gymApp.features.subscription.application.usecases.query;

import com.jame.dev.gymApp.features.subscription.api.response.SubscriptionResponse;

import java.util.UUID;

public interface GetByIdSubscriptionUseCase {
    SubscriptionResponse getById(final UUID id);
}
