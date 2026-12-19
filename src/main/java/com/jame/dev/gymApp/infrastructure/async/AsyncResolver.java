package com.jame.dev.gymApp.infrastructure.async;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;
import java.util.function.Supplier;

public class AsyncResolver {

   public static <T> T getResult(final Supplier<T> supplier, final int timeoutSeconds) {
      try {
         return CompletableFuture
            .supplyAsync(supplier)
            .get(timeoutSeconds, TimeUnit.SECONDS);
      } catch (InterruptedException | ExecutionException | TimeoutException e) {
         throw new RuntimeException("Timeout reached.", e);
      }
   }

   public static <T, R> R getResultAndThen(final Supplier<T> supplier, final Function<T, R> then, final int seconds) {
      try {
         return CompletableFuture
            .supplyAsync(supplier)
            .thenApply(then)
            .get(seconds, TimeUnit.SECONDS);
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         throw new RuntimeException("Execution interrupted.", e);
      } catch (ExecutionException | TimeoutException e) {
         throw new RuntimeException("Timeout reached.", e);
      }
   }

   public static void runAsync(final Supplier<Void> consumer, final long timeoutSeconds) {
      CompletableFuture.supplyAsync(consumer)
         .orTimeout(timeoutSeconds, TimeUnit.SECONDS)
         .exceptionally(ex -> {
            throw new RuntimeException("Timeout reached, try again latter", ex);
         });
   }
}
