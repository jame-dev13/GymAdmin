package com.jame.dev.gymApp.features.payments.infrastructure.persistence;

import com.jame.dev.gymApp.features.customer.domain.model.CustomerEntity;
import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentJpaMapper {

   @Mapping(target = "paymentStatus", source = "status")
   @Mapping(target = "subscriptionId", source = "paymentEntity.subscription.id")
   @Mapping(target = "customerId", source = "paymentEntity.customer.id")
   Payment toDomain(PaymentEntity paymentEntity);

   @Mapping(target = "id", source = "payment.id")
   @Mapping(target = "status", source = "payment.paymentStatus")
   @Mapping(target = "createdAt", source = "payment.createdAt")
   @Mapping(target = "subscription", source = "subscriptionEntity")
   @Mapping(target = "customer", expression = "java(mapCustomer(subscriptionEntity))")
   PaymentEntity toEntity(Payment payment, SubscriptionEntity subscriptionEntity);

   default CustomerEntity mapCustomer(SubscriptionEntity subscriptionEntity) {
      return subscriptionEntity.getCustomer();
   }
}
