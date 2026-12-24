package com.jame.dev.gymApp.features.customer.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.jame.dev.gymApp.features.customer.domain.model.CustomerAddressInfo;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

@Builder
public record CustomerResponse(
   @JsonProperty("id") UUID id,
   @JsonProperty("customerName") String customerName,
   @JsonProperty("customerEmail") String customerEmail,
   @JsonProperty("contact") String contact,
   @JsonProperty("isSubscriber") boolean isSubscriber,
   @JsonProperty("subscriptionId") @Nullable UUID subscriptionId,
   @JsonProperty("addressInfo") CustomerAddressInfo addressInfo
) {
}
