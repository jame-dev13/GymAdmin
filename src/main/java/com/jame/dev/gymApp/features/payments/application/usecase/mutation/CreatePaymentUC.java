package com.jame.dev.gymApp.features.payments.application.usecase.mutation;

import com.jame.dev.gymApp.features.payments.application.command.PaymentCommand;

public interface CreatePaymentUC {
   void create(PaymentCommand command);
}
