package com.jame.dev.gymApp.features.subscription.application.usecases.validation;

import java.util.UUID;

public interface ExistsByIdAndCustomerEmailUseCase {
    boolean existsByIdAndCustomerEmail(final UUID id, final String email);
}
