package com.jame.dev.gymApp.features.customer.application.usecases.mutation;

import com.jame.dev.gymApp.features.customer.api.request.CustomerRequest;
import com.jame.dev.gymApp.features.customer.api.request.CustomerUpdateRequest;
import com.jame.dev.gymApp.features.customer.api.response.CustomerResponse;

import java.util.UUID;

public interface UpdateCustomerUseCase {
    CustomerResponse update(final UUID id, final CustomerRequest request);
    CustomerResponse update(final UUID id, final CustomerUpdateRequest request);
}
