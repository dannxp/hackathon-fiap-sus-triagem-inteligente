package br.com.fiap.triagem.domain.model;

import java.time.Instant;
import java.util.UUID;

public record PriorityReview(
        UUID id,
        UUID encounterId,
        Priority previousPriority,
        Priority newPriority,
        String reviewerReference,
        String reason,
        Instant reviewedAt) {
}
