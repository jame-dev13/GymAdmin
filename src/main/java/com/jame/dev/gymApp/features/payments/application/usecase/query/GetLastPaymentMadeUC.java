package com.jame.dev.gymApp.features.payments.application.usecase.query;

import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.payments.domain.model.Payment;

public interface GetLastPaymentMadeUC {
   Payment getLastPaymentMade(final AuthPrincipal authPrincipal);
}
