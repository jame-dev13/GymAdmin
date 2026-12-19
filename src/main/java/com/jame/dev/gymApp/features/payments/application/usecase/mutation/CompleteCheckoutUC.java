package com.jame.dev.gymApp.features.payments.application.usecase.mutation;

import com.jame.dev.gymApp.features.payments.application.type.CompletedCheckoutResult;
import com.jame.dev.gymApp.features.payments.domain.event.CompletedCheckoutEvent;

public interface CompleteCheckoutUC {
   CompletedCheckoutResult checkout(CompletedCheckoutEvent checkoutEvent);
}
