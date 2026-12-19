package com.jame.dev.gymApp.features.payments.infrastructure.stripe.handler;

import com.jame.dev.gymApp.features.payments.infrastructure.stripe.exception.StripePayloadException;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EventSessionDeserializerHandler {

   public static Session handleDeserializeEvent(final Event event) {
      final EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
      final StripeObject stripeObject;
      try {
         stripeObject = deserializer.deserializeUnsafe();
      } catch (EventDataObjectDeserializationException e) {
         log.warn(e.getMessage());
         throw new StripePayloadException("Cannot deserialize stripe object");
      }

      if(!(stripeObject instanceof final Session session)){
         throw new StripePayloadException("Stripe object malformed.");
      }
      return session;
   }
}
