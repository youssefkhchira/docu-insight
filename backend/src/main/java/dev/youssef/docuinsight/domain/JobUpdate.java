package dev.youssef.docuinsight.domain;

import java.time.Instant;

import java.util.UUID;
public record JobUpdate(UUID jobId, String status, String message, Instant timestamp) {
    public static JobUpdate of(UUID id, String status, String message) {
        return new JobUpdate(id, status, message, Instant.now());
    }
}
