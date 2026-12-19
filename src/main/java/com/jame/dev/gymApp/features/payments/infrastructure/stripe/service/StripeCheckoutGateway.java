package com.jame.dev.gymApp.features.payments.infrastructure.stripe.service;

import com.jame.dev.gymApp.domain.exception.NotFoundException;
import com.jame.dev.gymApp.features.payments.domain.model.SessionState;
import com.jame.dev.gymApp.features.payments.domain.model.SessionStatus;
import com.jame.dev.gymApp.features.payments.infrastructure.stripe.exception.StripeSessionException;
import com.stripe.exception.StripeException;
import com.stripe.model.Invoice;
import com.stripe.model.InvoicePayment;
import com.stripe.model.Subscription;
import com.stripe.model.checkout.Session;
import com.stripe.net.RequestOptions;
import com.stripe.param.InvoiceRetrieveParams;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.stereotype.Service;

@Service
public class StripeCheckoutGateway {

   public Session createSession(final SessionCreateParams params) {
      try {
         return Session.create(params);
      } catch (StripeException e) {
         throw new StripeSessionException("Cannot create Stripe session now.", e);
      }
   }

   public Session retrieveSession(final String sessionId) {
      try {
         return Session.retrieve(sessionId);
      } catch (StripeException e) {
         throw new StripeSessionException("Cannot retrieve stripe session now.", e);
      }
   }

   public SessionState retrieveState(final String sessionId) {
      try {
         final var session = Session.retrieve(sessionId);
         return new SessionState(sessionId, session.getInvoice(), session.getSubscription(), mapSessionStatus(session), getPaymentLink(session));
      } catch (StripeException e) {
         throw new StripeSessionException("Cannot retrieve stripe session now.", e);
      }
   }

   public String getInvoiceFromSubscription(String subscriptionId) {
      try{
          final Subscription subscription = Subscription.retrieve(subscriptionId);
          return subscription.getLatestInvoice();
      }catch(StripeException e){
         throw new StripeSessionException("Cannot retrieve payment intent.", e);
      }
   }

   public String getIntentIdFromInvoice(String invoiceId) {
      final InvoiceRetrieveParams invoiceRetrieveParams = InvoiceRetrieveParams.builder()
         .addExpand("payments")
         .build();

      try {
         final Invoice invoice = Invoice.retrieve(invoiceId, invoiceRetrieveParams, RequestOptions.getDefault());

         return invoice.getPayments().getData().stream()
            .filter(payment -> payment != null && "paid".equals(payment.getStatus()))
            .map(InvoicePayment::getPayment)
            .filter(p -> p.getPaymentIntent() != null)
            .findFirst()
            .map(InvoicePayment.Payment::getPaymentIntent)
            .orElseThrow(() -> new NotFoundException("Payment intent not found."));
      } catch (StripeException e) {
         throw new StripeSessionException("Cannot retrieve payment intent.", e);
      }
   }

   private String getPaymentLink(Session session) {
      return switch (session.getStatus()) {
         case "open" -> session.getUrl();
         case "expired" -> session.getAfterExpiration().getRecovery().getUrl();
         default -> null;
      };
   }

   private SessionStatus mapSessionStatus(Session session) {
      return switch (session.getPaymentStatus()) {
         case "paid" -> SessionStatus.PAID;
         case "unpaid" -> {
            switch (session.getStatus()) {
               case "open" -> {
                  yield SessionStatus.OPEN;
               }
               case "expired" -> {
                  yield SessionStatus.EXPIRED;
               }
               default -> throw new IllegalStateException("Payment is already completed.");
            }
         }
         default -> throw new IllegalStateException("This actions is 'No payment required'.");
      };
   }

}
