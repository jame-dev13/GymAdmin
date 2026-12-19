package com.jame.dev.gymApp.features.payments.infrastructure.persistence;

import com.jame.dev.gymApp.features.customer.domain.model.CustomerEntity;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentMethod;
import com.jame.dev.gymApp.features.payments.domain.model.PaymentStatus;
import com.jame.dev.gymApp.features.subscription.domain.model.SubscriptionEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "payments", indexes = {
   @Index(name = "idx_payment_stripe_session_id", columnList = "stripe_session_id", unique = true),
   @Index(name = "idx_payment_customer_id", columnList = "customer_id"),
   @Index(name = "idx_payment_created_at", columnList = "created_at")
})
@SQLDelete(sql = "UPDATE payments SET active = false, deleted_at = NOW() WHERE id = ?")
@SQLRestriction("active = true")
@DynamicUpdate
@EntityListeners(AuditingEntityListener.class)
public class PaymentEntity {

   @Id
   @GeneratedValue
   @UuidGenerator(style = UuidGenerator.Style.VERSION_6)
   @Column(name= "id", nullable = false)
   @Setter(AccessLevel.NONE)
   private UUID id;

   @Column(name = "stripe_session_id", nullable = false, unique = true)
   @NonNull
   private String stripeSessionId;

   @Column(name = "stripe_payment_intent_id")
   private String stripePaymentIntentId;

   @Column(name = "stripe_subscription_id")
   private String stripeSubscriptionId;

   @Column(name = "amount", nullable = false, precision = 10, scale = 2)
   @NonNull
   private BigDecimal amount;

   @Column(name = "currency", nullable = false, length = 6)
   @NonNull
   private String currency;

   @Enumerated(EnumType.STRING)
   @Column(name = "status", nullable = false, length = 12)
   @NonNull
   private PaymentStatus status;

   @Enumerated(EnumType.STRING)
   @Column(name = "payment_method", nullable = false, length = 12)
   @NonNull
   private PaymentMethod paymentMethod;

   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(
      name = "subscription_id",
      nullable = false,
      foreignKey = @ForeignKey(
         name = "fk_payment_subscription_id",
         foreignKeyDefinition = "FOREIGN KEY (subscription_id) REFERENCES subscriptions(id) ON DELETE CASCADE"
      )
   )
   @NonNull
   private SubscriptionEntity subscription;

   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(
      name = "customer_id",
      nullable = false,
      foreignKey = @ForeignKey(
         name = "fk_payment_customer_id",
         foreignKeyDefinition = "FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE"
      )
   )
   @NonNull
   private CustomerEntity customer;

   @Column(name = "active", nullable = false)
   @Builder.Default
   private boolean active = true;

   @Column(name = "created_at", updatable = false, nullable = false)
   @CreatedDate
   private Instant createdAt;

   @Column(name = "updated_at")
   @LastModifiedDate
   private Instant updatedAt;

   @Column(name = "deleted_at")
   private Instant deletedAt;
}
