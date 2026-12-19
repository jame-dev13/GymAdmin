package com.jame.dev.gymApp.features.payments.application.contract;

import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.subscription.api.request.SubscriptionCurrentRequest;
import com.jame.dev.gymApp.features.subscription.api.response.SubscriptionCheckoutResponse;

public interface PaymentCheckoutService {
    SubscriptionCheckoutResponse createCheckoutSessionFrom(final AuthPrincipal principal, final SubscriptionCurrentRequest request);
}
