package org.example.broker.model;

import java.time.Instant;
import java.util.UUID;

public record Message(
        UUID id,
        String key,
        String payload,
        Instant timestamp,
        long offset
) {
}
