package com.jame.dev.gymApp.features.payments.application.usecase.query;

import com.jame.dev.gymApp.application.dto.PageDto;
import com.jame.dev.gymApp.features.auth.domain.model.AuthPrincipal;
import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import org.springframework.data.domain.Pageable;

public interface GetPaymentPageByCurrentUC {
   PageDto<Payment> get(final AuthPrincipal authPrincipal, final String search, final Pageable pageable);
}
