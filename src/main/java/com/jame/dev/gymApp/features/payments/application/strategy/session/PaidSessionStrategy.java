package com.jame.dev.gymApp.features.payments.application.strategy.session;

import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.payments.api.response.PaymentRetryResponse;
import com.jame.dev.gymApp.features.payments.application.usecase.mutation.CompleteCheckoutUC;
import com.jame.dev.gymApp.features.payments.domain.event.CompletedCheckoutEvent;
import com.jame.dev.gymApp.features.payments.domain.model.SessionState;
import com.jame.dev.gymApp.features.payments.domain.model.SessionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaidSessionStrategy implements SessionStrategy {
   private final CompleteCheckoutUC completedCheckoutUseCase;

   @Override
   public boolean supports(SessionStatus sessionStatus) {
      return sessionStatus == SessionStatus.PAID;
   }

   @Override
   public ResponseEntity<PaymentRetryResponse> handle(SessionState sessionState, AuthPrincipal principal) {
      final var event = CompletedCheckoutEvent.builder()
         .stripeSessionId(sessionState.sessionId())
         .stripePaymentIntentId(sessionState.intentId())
         .stripeSubscriptionId(sessionState.subscriptionSessionId())
         .customerEmail(principal.username())
         .build();

      completedCheckoutUseCase.checkout(event);
      return ResponseEntity.ok().build();
   }
}
