package com.jame.dev.gymApp.features.auth.domain.event;

public record UserRegisteredEvent(String email, String rawPassword) {
}
