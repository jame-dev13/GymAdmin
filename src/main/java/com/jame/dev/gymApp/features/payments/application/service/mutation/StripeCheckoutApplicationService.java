package com.jame.dev.gymApp.features.payments.application.service.mutation;

import com.jame.dev.gymApp.domain.exception.NotFoundException;
import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.payments.application.contract.PaymentCheckoutService;
import com.jame.dev.gymApp.features.payments.infrastructure.stripe.service.StripeCheckoutGateway;
import com.jame.dev.gymApp.features.payments.infrastructure.stripe.session.utils.SessionParams;
import com.jame.dev.gymApp.features.subscription.api.request.SubscriptionCurrentRequest;
import com.jame.dev.gymApp.features.subscription.api.response.SubscriptionCheckoutResponse;
import com.jame.dev.gymApp.features.subscription.domain.model.MembershipEntity;
import com.jame.dev.gymApp.features.subscription.infrastructure.persistence.MembershipRepository;
import com.jame.dev.gymApp.infrastructure.security.lock.CheckLockProcess;
import com.jame.dev.gymApp.infrastructure.security.lock.LockKeys;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@CheckLockProcess(keys = {LockKeys.PG_RESTORE})
@Transactional(readOnly = true)
public class StripeCheckoutApplicationService implements PaymentCheckoutService {

   private final MembershipRepository membershipRepository;
   private final StripeCheckoutGateway stripeCheckoutGateway;
   private final SessionParams sessionParams;

   @Override
   public SubscriptionCheckoutResponse createCheckoutSessionFrom(AuthPrincipal principal, SubscriptionCurrentRequest request) {
      final MembershipEntity membershipEntity = membershipRepository.findByMembership(request.membership())
         .orElseThrow(() -> new NotFoundException("Membership not found for membership given: " + request.membership()));

      final SessionCreateParams params = sessionParams.getParams(
         membershipEntity,
         principal.username()
      );

      final Session session = stripeCheckoutGateway.createSession(params);

      return SubscriptionCheckoutResponse.builder()
         .sessionUrl(session.getUrl())
         .sessionId(session.getId())
         .paymentIndent(session.getPaymentIntent())
         .paymentSubscription(session.getSubscription())
         .build();
   }
}
