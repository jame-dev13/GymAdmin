package com.jame.dev.gymApp.features.payments.application.strategy.session;

import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.payments.api.response.PaymentRetryResponse;
import com.jame.dev.gymApp.features.payments.domain.model.SessionState;
import com.jame.dev.gymApp.features.payments.domain.model.SessionStatus;
import org.springframework.http.ResponseEntity;

public interface SessionStrategy {
   boolean supports(SessionStatus sessionStatus);

   ResponseEntity<PaymentRetryResponse> handle(SessionState sessionState, AuthPrincipal principal);
}
