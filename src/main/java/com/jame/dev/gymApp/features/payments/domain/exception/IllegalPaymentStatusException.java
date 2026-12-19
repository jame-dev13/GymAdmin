package com.jame.dev.gymApp.features.payments.domain.exception;

import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;

public class IllegalPaymentStatusException extends RuntimeException {
   public IllegalPaymentStatusException(PaymentStatus paymentStatus, String action) {
      super("Payment status '%s' is not acceptable to: %s action.".formatted(paymentStatus, action));
   }
}
