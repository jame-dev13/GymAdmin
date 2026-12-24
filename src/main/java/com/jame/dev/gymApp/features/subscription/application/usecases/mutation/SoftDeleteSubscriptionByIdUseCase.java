package com.jame.dev.gymApp.features.subscription.application.usecases.mutation;

import java.util.UUID;

public interface SoftDeleteSubscriptionByIdUseCase {
    void softDeleteById(final UUID id);
}
