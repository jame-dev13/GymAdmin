package com.jame.dev.gymApp.features.payments.application.usecase.query;

import com.jame.dev.gymApp.application.dto.PageDto;
import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import org.springframework.data.domain.Pageable;

public interface GetPaymentPageUC {
   PageDto<Payment> getPage(final Pageable pageable, final String search);
}
