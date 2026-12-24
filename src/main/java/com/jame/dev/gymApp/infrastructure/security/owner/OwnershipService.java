package com.jame.dev.gymApp.infrastructure.security.owner;

import lombok.NonNull;
import org.springframework.security.core.Authentication;

import java.util.UUID;

public interface OwnershipService {
   boolean isOwner(final UUID id, final @NonNull Authentication authentication);
   boolean isOwner(final String customerEmail, @NonNull Authentication authentication);
}
