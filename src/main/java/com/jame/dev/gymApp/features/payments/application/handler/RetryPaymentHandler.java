package com.jame.dev.gymApp.features.payments.application.handler;

import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.payments.api.response.PaymentRetryResponse;
import com.jame.dev.gymApp.features.payments.application.strategy.session.SessionStrategy;
import com.jame.dev.gymApp.features.payments.domain.exception.PaymentNotFoundException;
import com.jame.dev.gymApp.features.payments.domain.exception.UnsupportedSessionStatusException;
import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;
import com.jame.dev.gymApp.features.payments.domain.model.SessionState;
import com.jame.dev.gymApp.features.payments.domain.repository.PaymentQueryRepository;
import com.jame.dev.gymApp.features.payments.infrastructure.stripe.service.StripeCheckoutGateway;
import com.jame.dev.gymApp.infrastructure.async.AsyncResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Service
public class RetryPaymentHandler {

   private final List<SessionStrategy> sessionStrategies;
   private final PaymentQueryRepository paymentQueryRepository;
   private final StripeCheckoutGateway stripeCheckoutGateway;

   public ResponseEntity<PaymentRetryResponse> handleSubscriptionPaymentRetry(final AuthPrincipal principal) {
      final UUID customerId = principal.id();
      final String sessionId = paymentQueryRepository. findByCustomerIdAndStatus(customerId, PaymentStatus.PENDING)
         .map(Payment::getStripeSessionId)
         .orElseThrow(() -> new PaymentNotFoundException("Payment not found for customer: " + customerId));

      final SessionState state = AsyncResolver.getResult(
         () -> stripeCheckoutGateway.retrieveState(sessionId), 20
      );

      log.info("Session located: {}", state.sessionId());

      return sessionStrategies.stream()
         .filter(st -> st.supports(state.sessionStatus()))
         .findFirst()
         .map(st -> st.handle(state, principal))
         .orElseThrow(() -> new UnsupportedSessionStatusException(state.sessionStatus() + " unsupported."));
   }
}
