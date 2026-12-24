package com.jame.dev.gymApp.features.customer.application.usecases.mutation;

import java.util.UUID;

public interface HardDeleteCustomerByIdUseCase {
    void hardDeleteById(final UUID id);
}
