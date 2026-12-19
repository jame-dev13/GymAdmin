package com.jame.dev.gymApp.features.payments.domain.exception;

import com.jame.dev.gymApp.domain.exception.NotFoundException;

public class PaymentNotFoundException extends NotFoundException {
   public PaymentNotFoundException(String message) {
      super(message);
   }
   public PaymentNotFoundException() {
      super("Payment not found.");
   }
}
