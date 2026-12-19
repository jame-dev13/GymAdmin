package com.jame.dev.gymApp.features.payments.application.service.query;

import com.jame.dev.gymApp.application.dto.PageDto;
import com.jame.dev.gymApp.application.model.CacheValues;
import com.jame.dev.gymApp.application.support.mapper.PageMapper;
import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.payments.application.usecase.query.GetPaymentPageByCurrentUC;
import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.payments.domain.repository.PaymentQueryRepository;
import com.jame.dev.gymApp.infrastructure.security.lock.CheckLockProcess;
import com.jame.dev.gymApp.infrastructure.security.lock.LockKeys;
import com.jame.dev.gymApp.infrastructure.sort.SortPropertyResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@CheckLockProcess(keys = {LockKeys.PG_RESTORE})
public class GetPaymentPageByCurrentUCService implements GetPaymentPageByCurrentUC {
   private final PaymentQueryRepository paymentQueryRepository;
   private final PageMapper pageMapper;
   private final SortPropertyResolver paymentSortResolver;

   @Override
   @Cacheable(
      value = CacheValues.PAYMENTS,
      keyGenerator = "pageKeyGenerator",
      unless = "#result == null || #result.content.isEmpty()"
   )
   public PageDto<Payment> get(AuthPrincipal authPrincipal, String search, Pageable pageable) {
      final Pageable pageableWrapped = paymentSortResolver.resolve(pageable);
      final var domainPage = paymentQueryRepository.findPaymentPage(authPrincipal.id(), search, pageableWrapped);
      return pageMapper.toPageDto(domainPage);
   }
}
