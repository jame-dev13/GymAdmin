package com.jame.dev.gymApp.features.user.infrastructure.persistence;

import com.jame.dev.gymApp.features.auth.application.model.AuthProvider;
import com.jame.dev.gymApp.features.customer.domain.model.CustomerEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Builder
@Entity
@Table(name = "users", indexes = {
   @Index(name = "idx_users_email_unq", columnList = "email", unique = true),
   @Index(name = "idx_users_pagination", columnList = "id, active")
})
@SQLDelete(sql = "UPDATE users SET active = false, deleted_at = NOW() WHERE id = ?", table = "users")
@EntityListeners(AuditingEntityListener.class)
@SQLRestriction("active = true")
@EqualsAndHashCode(onlyExplicitlyIncluded = true, cacheStrategy = EqualsAndHashCode.CacheStrategy.LAZY)
public class UserEntity {

   @Id
   @GeneratedValue
   @UuidGenerator(style = UuidGenerator.Style.VERSION_6)
   @Column(name = "id", nullable = false)
   @EqualsAndHashCode.Include
   private UUID id;

   @NotBlank(message = "Name Field cannot be empty.")
   @Column(name = "name", length = 150, nullable = false)
   private String name;

   @Email(message = "Email format not acceptable.")
   @Column(name = "email", length = 120, nullable = false, unique = true)
   private String email;

   @Column(name = "password")
   @ToString.Exclude
   private String password;

   @Enumerated(EnumType.STRING)
   @Column(name = "auth_provider", length = 15, nullable = false)
   private AuthProvider provider;

   @EqualsAndHashCode.Exclude
   @ToString.Exclude
   @ManyToMany(fetch = FetchType.EAGER)
   @JoinTable(name = "user_roles",
      joinColumns = @JoinColumn(name = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "role_id"))
   @Builder.Default
   private Set<RoleEntity> roles = new HashSet<>();

   @Column(name = "created_at", updatable = false, nullable = false)
   @CreatedDate
   private Instant createdAt;

   @Column(name = "updated_at")
   @LastModifiedDate
   private Instant updatedAt;

   @Column(name = "deleted_at")
   private Instant deletedAt;

   @Column(name = "active", nullable = false)
   @Builder.Default
   private boolean active = true;

   @OneToOne(
      mappedBy = "user",
      orphanRemoval = true
   )
   private CustomerEntity customerEntity;
}
