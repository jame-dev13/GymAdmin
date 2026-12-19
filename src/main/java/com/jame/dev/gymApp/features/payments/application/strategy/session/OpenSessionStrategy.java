package com.jame.dev.gymApp.features.payments.application.strategy.session;

import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.payments.api.response.PaymentRetryResponse;
import com.jame.dev.gymApp.features.payments.domain.model.SessionState;
import com.jame.dev.gymApp.features.payments.domain.model.SessionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OpenSessionStrategy implements SessionStrategy {
   @Override
   public boolean supports(SessionStatus sessionStatus) {
      return sessionStatus == SessionStatus.OPEN;
   }

   @Override
   public ResponseEntity<PaymentRetryResponse> handle(SessionState sessionState, AuthPrincipal ignored) {
      return ResponseEntity.ok(new PaymentRetryResponse(sessionState.paymentUrl()));
   }
}
