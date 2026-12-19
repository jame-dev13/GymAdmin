package com.jame.dev.gymApp.features.payments.application.service.query;

import com.jame.dev.gymApp.application.dto.PageDto;
import com.jame.dev.gymApp.application.model.CacheValues;
import com.jame.dev.gymApp.application.support.mapper.PageMapper;
import com.jame.dev.gymApp.features.payments.application.usecase.query.GetPaymentPageUC;
import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.payments.domain.repository.PaymentQueryRepository;
import com.jame.dev.gymApp.features.payments.infrastructure.specification.PaymentSpecification;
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
public class GetPaymentPageUCService implements GetPaymentPageUC {
   private final PaymentQueryRepository paymentQueryRepository;
   private final SortPropertyResolver paymentSortResolver;
   private final PageMapper pageMapper;

   @Override
   @Cacheable(
      value = CacheValues.PAYMENTS,
      keyGenerator = "pageKeyGenerator",
      unless = "#result == null || #result.content.isEmpty()"
   )
   public PageDto<Payment> getPage(Pageable pageable, String search) {
      final var pageableValid = paymentSortResolver.resolve(pageable);
      final var specification = PaymentSpecification.hasSearchIn(search);
      final var page = paymentQueryRepository.findPage(specification, pageableValid);
      return pageMapper.toPageDto(page);
   }
}
