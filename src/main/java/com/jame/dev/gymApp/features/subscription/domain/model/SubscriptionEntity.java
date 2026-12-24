package com.jame.dev.gymApp.features.subscription.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.jame.dev.gymApp.features.customer.domain.model.CustomerEntity;
import com.jame.dev.gymApp.features.notification.domain.model.SubscriberNotificationEntity;
import com.jame.dev.gymApp.features.payments.infrastructure.persistence.PaymentEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true, cacheStrategy = EqualsAndHashCode.CacheStrategy.LAZY)
@Builder
@Table(name = "subscriptions", indexes = {
   @Index(name = "idx_subscription_customer_id", columnList = "customer_id"),
   @Index(name = "idx_subscriptions_pagination", columnList = "id, active")
})
@SQLDelete(sql = """
   UPDATE subscriptions
   SET
      active = false,
      deleted_at = NOW(),
      status = 'DROPPED'
   WHERE id = ?
   """)
@SQLRestriction("active = true")
@DynamicUpdate
@EntityListeners(AuditingEntityListener.class)
public class SubscriptionEntity {

   @Id
   @GeneratedValue
   @UuidGenerator(style = UuidGenerator.Style.VERSION_6)
   @Column(name = "id", nullable = false)
   @EqualsAndHashCode.Include
   private UUID id;

   @ManyToOne(optional = false)
   @JoinColumn(
      name = "customer_id",
      nullable = false,
      foreignKey = @ForeignKey(
         name = "fk_subscription_customer_id",
         foreignKeyDefinition = "FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE"
      )
   )
   @NonNull
   @ToString.Exclude
   private CustomerEntity customer;

   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(name = "membership_id")
   @NonNull
   private MembershipEntity membership;

   @OneToMany(fetch = FetchType.LAZY, cascade = {
      CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH
   })
   @JoinTable(name = "subscription_periods",
      joinColumns = @JoinColumn(name = "subscription_id"),
      inverseJoinColumns = @JoinColumn(name = "period_id"),
      indexes = @Index(name = "idx_subscription_period_unique", columnList = "period_id"),
      foreignKey = @ForeignKey(
         name = "fk_subscription_period_id",
         foreignKeyDefinition = "FOREIGN KEY (subscription_id) REFERENCES subscriptions(id) ON DELETE CASCADE"
      )
   )
   @Builder.Default
   @ToString.Exclude
   private List<PeriodEntity> subscriptionPeriods = new LinkedList<>();

   @Column(name = "created_at", updatable = false, nullable = false)
   @CreatedDate
   private Instant createdAt;

   @Column(name = "updated_at")
   @LastModifiedDate
   private Instant updatedAt;

   @Column(name = "deleted_at")
   private Instant deletedAt;

   @Column(name = "active", nullable = false)
   private boolean active = true;

   @OneToMany(
      mappedBy = "subscription",
      fetch = FetchType.LAZY,
      cascade = {CascadeType.REMOVE, CascadeType.MERGE, CascadeType.REFRESH},
      orphanRemoval = true)
   @JsonIgnore
   @Builder.Default
   @ToString.Exclude
   private List<PaymentEntity> payments = new LinkedList<>();

   @OneToMany(
      mappedBy = "subscription",
      fetch = FetchType.LAZY,
      cascade = {CascadeType.REMOVE, CascadeType.MERGE},
      orphanRemoval = true
   )
   @JsonIgnore
   @Builder.Default
   @ToString.Exclude
   private List<SubscriberNotificationEntity> notifications = new LinkedList<>();

   @Column(name = "status", nullable = false, length = 12)
   @Enumerated(EnumType.STRING)
   private SubscriptionStatus status;

}

