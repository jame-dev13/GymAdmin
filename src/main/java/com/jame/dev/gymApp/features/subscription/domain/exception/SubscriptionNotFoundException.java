package com.jame.dev.gymApp.features.subscription.domain.exception;

import com.jame.dev.gymApp.domain.exception.NotFoundException;

public class SubscriptionNotFoundException extends NotFoundException {
   public SubscriptionNotFoundException(String message) {
      super(message);
   }
   public SubscriptionNotFoundException() {
      super("Subscription not found.");
   }
}
