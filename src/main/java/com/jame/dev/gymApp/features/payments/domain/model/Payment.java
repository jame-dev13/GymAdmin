package com.jame.dev.gymApp.features.payments.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@Builder
public class Payment {
   private UUID id;
   private final String stripeSessionId;
   private String stripePaymentIntentId;
   private String stripeSubscriptionId;
   private final BigDecimal amount;
   private final String currency;
   private PaymentStatus paymentStatus;
   private final PaymentMethod paymentMethod;
   private Instant createdAt;
   private final UUID customerId;
   private final UUID subscriptionId;

   public void authorizePayment() {
      if (paymentStatus == PaymentStatus.COMPLETED) {
         throw new IllegalStateException("Payment is already completed.");
      }
      this.paymentStatus = PaymentStatus.COMPLETED;
   }

   public void finalizePayment() {
      if (paymentStatus == PaymentStatus.FINALIZED) {
         throw new IllegalStateException("Payment is already finalized");
      }
      this.paymentStatus = PaymentStatus.FINALIZED;
   }

   public void setStripeSubscriptionId(final String subscriptionId) {
      this.stripeSubscriptionId = Objects.requireNonNull(subscriptionId, "Stripe subscriptionId is required to setup");
   }

   public void setStripeIntentId(final String intentId) {
      this.stripePaymentIntentId = Objects.requireNonNull(intentId, "Stripe intendId is required to setup");
   }

   @Override
   public String toString() {
      return "Payment{" +
             "id=" + id +
             ", stripeSessionId='" + stripeSessionId + '\'' +
             ", stripePaymentIntentId='" + stripePaymentIntentId + '\'' +
             ", stripeSubscriptionId='" + stripeSubscriptionId + '\'' +
             ", amount=" + amount +
             ", currency='" + currency + '\'' +
             ", paymentStatus=" + paymentStatus +
             ", paymentMethod=" + paymentMethod +
             ", createdAt=" + createdAt +
             ", customerId=" + customerId +
             ", subscriptionId=" + subscriptionId +
             '}';
   }
}
