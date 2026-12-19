package com.jame.dev.gymApp.features.payments.infrastructure.stripe.exception;

public class StripePayloadException extends RuntimeException {
   public StripePayloadException(String message) {
      super(message);
   }
}
