package com.jame.dev.gymApp.features.customer.application.usecases.mutation;

import java.util.UUID;

public interface SoftDeleteCustomerByIdUseCase {
    void softDeleteById(final UUID id);
}
