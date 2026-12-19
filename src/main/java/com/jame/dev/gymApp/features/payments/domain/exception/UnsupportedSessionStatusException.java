package com.jame.dev.gymApp.features.payments.domain.exception;

public class UnsupportedSessionStatusException extends RuntimeException {
   public UnsupportedSessionStatusException(String message) {
      super(message);
   }
}
