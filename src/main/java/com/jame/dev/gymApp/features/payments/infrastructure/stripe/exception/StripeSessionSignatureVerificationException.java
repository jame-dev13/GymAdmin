package com.jame.dev.gymApp.features.payments.infrastructure.stripe.exception;

public class StripeSessionSignatureVerificationException extends RuntimeException {
   public StripeSessionSignatureVerificationException(String message) {
      super(message);
   }
}
