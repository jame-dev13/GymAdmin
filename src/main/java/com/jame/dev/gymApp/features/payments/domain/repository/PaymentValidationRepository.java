package com.jame.dev.gymApp.features.payments.domain.repository;

import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;

public interface PaymentValidationRepository {
   boolean existsBySessionIdAndPaymentStatus(String sessionId, PaymentStatus paymentStatus);
}
