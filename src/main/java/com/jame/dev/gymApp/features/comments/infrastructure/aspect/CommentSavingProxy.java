package com.jame.dev.gymApp.features.comments.infrastructure.aspect;

import com.jame.dev.gymApp.features.comments.application.model.Commentable;
import com.jame.dev.gymApp.features.comments.infrastructure.filter.OffenseTextFilter;
import com.jame.dev.gymApp.infrastructure.async.AsyncResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.function.Supplier;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class CommentSavingProxy {

   @Lazy
   private final OffenseTextFilter offenseTextFilter;

   @Around("@annotation(com.jame.dev.gymApp.features.comments.infrastructure.annotation.OffenseFilter)")
   public Object interceptCommentSavingFlow(ProceedingJoinPoint pj) throws Throwable {
      log.info("Comment Saving proxy reached.");
      try {
         final Commentable commentable = Arrays.stream(pj.getArgs())
            .filter(Commentable.class::isInstance)
            .map(Commentable.class::cast)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("'comment' parameter not    found."));

         final Supplier<Void> offenseFilter = () -> {
            offenseTextFilter.applyFilter(commentable.comment());
            return null;
         };

         AsyncResolver.runAsync(offenseFilter, 20);

         return pj.proceed();
      } catch (Throwable th) {
         log.error("{}", th.getMessage(), th);
         throw th;
      }
   }
}
