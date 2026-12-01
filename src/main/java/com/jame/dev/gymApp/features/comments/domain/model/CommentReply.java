package com.jame.dev.gymApp.features.comments.domain.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Builder
public record CommentReply(
   @JsonProperty("replyId") String replyId,
   @JsonProperty("replyFrom") String from,
   @JsonProperty("replyText") String replyText,
   @JsonProperty("createdAt") Instant createdAt,
   @JsonProperty("updatedAt") Instant updatedAt
) {
   public CommentReply {
      replyId = Objects.requireNonNullElseGet(replyId, () -> UUID.randomUUID().toString());
      createdAt = Objects.requireNonNullElseGet(createdAt, Instant::now);
   }
}
