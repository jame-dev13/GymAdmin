package com.jame.dev.gymApp.features.audit.application.support.strategy.state.after;

import com.jame.dev.gymApp.features.audit.application.model.AuditExecutionContext;
import com.jame.dev.gymApp.features.audit.domain.model.AuditLogAction;
import com.jame.dev.gymApp.features.audit.infrastructure.audit_strategy.AuditAfterResolver;
import com.jame.dev.gymApp.features.audit.infrastructure.parser.UuidParser;
import com.jame.dev.gymApp.features.audit.infrastructure.spel_evaluator.AuditLogExpressionEvaluator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class InsertAuditAfterResolver implements AuditAfterResolver {
   private final AuditLogExpressionEvaluator evaluator;
   private final UuidParser uuidParser;

   @Override
   public AuditLogAction action() {
      return AuditLogAction.INSERT;
   }

   @Override
   public void resolve(AuditExecutionContext context) {
      final String idStr = evaluator.evaluate(context.getAnnotation().entityId(), context.getResult());
      context.setEntityId(uuidParser.parseString(idStr));
      context.setResultValue(
         evaluator.evaluateAsObject(context.getAnnotation().result(), context.getResult())
      );
   }
}
