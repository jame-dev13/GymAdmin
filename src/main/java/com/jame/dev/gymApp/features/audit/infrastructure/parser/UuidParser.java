package com.jame.dev.gymApp.features.audit.infrastructure.parser;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UuidParser {

   public UUID parseString(String uuidStr) {
      try {
         return UUID.fromString(uuidStr);
      } catch (IllegalArgumentException e) {
         throw new RuntimeException("Cannot parse: " + uuidStr, e);
      }
   }
}
