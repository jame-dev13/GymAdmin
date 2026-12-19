package com.jame.dev.gymApp.features.payments.api.mapper;

import com.jame.dev.gymApp.application.dto.PageDto;
import com.jame.dev.gymApp.features.payments.api.response.PaymentResponse;
import com.jame.dev.gymApp.features.payments.domain.model.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

@Mapper(componentModel = "spring")
public interface PaymentApiMapper {

   @Mapping(target = "status", source = "paymentStatus")
   @Mapping(target = "createdAt", expression = "java(mapToHumanReadable(payment))")
   PaymentResponse toResponse(Payment payment);

   default Page<PaymentResponse> toPageResponse(PageDto<Payment> pageDto, final Pageable pageable) {
      final var content = pageDto.content().stream().map(this::toResponse).toList();
      return new PageImpl<>(content, pageable, pageDto.totalElements());
   }

   default String mapToHumanReadable(Payment payment) {
      if (Objects.isNull(payment.getCreatedAt())) return "No Timestamp";
      final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE MMMM, d yyyy HH:mm:ss")
         .withZone(ZoneId.systemDefault())
         .withLocale(Locale.US);
      return formatter.format(payment.getCreatedAt());
   }
}
