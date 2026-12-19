package com.jame.dev.gymApp.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.Instant;

@Embeddable
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class Timestamps {

   @Column(name = "created_at", updatable = false, nullable = false)
   @CreatedDate
   private Instant createdAt;

   @Column(name = "updated_at")
   @LastModifiedDate
   private Instant updatedAt;

   @Column(name = "deleted_at")
   private Instant deletedAt;
}
