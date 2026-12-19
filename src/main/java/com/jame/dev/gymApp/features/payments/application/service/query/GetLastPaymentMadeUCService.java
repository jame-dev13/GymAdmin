package com.jame.dev.gymApp.features.payments.application.service.query;

import com.jame.dev.gymApp.application.model.CacheValues;
import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.payments.application.usecase.query.GetLastPaymentMadeUC;
import com.jame.dev.gymApp.features.payments.domain.exception.PaymentNotFoundException;
import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.payments.domain.repository.PaymentQueryRepository;
import com.jame.dev.gymApp.infrastructure.security.lock.CheckLockProcess;
import com.jame.dev.gymApp.infrastructure.security.lock.LockKeys;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@CheckLockProcess(keys = {LockKeys.PG_RESTORE})
public class GetLastPaymentMadeUCService implements GetLastPaymentMadeUC {
   private final PaymentQueryRepository paymentQueryRepository;

   @Override
   @Cacheable(
      value = CacheValues.PAYMENTS,
      keyGenerator = "appKeyGenerator",
      unless = "#result == null"
   )
   public Payment getLastPaymentMade(AuthPrincipal authPrincipal) {
      return paymentQueryRepository.findLastPaymentByCustomerId(authPrincipal.id())
         .orElseThrow(() -> new PaymentNotFoundException("Last made payment not found"));
   }
}
