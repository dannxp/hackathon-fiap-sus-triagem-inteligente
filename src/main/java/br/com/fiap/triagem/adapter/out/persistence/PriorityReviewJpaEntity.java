package br.com.fiap.triagem.adapter.out.persistence;

import br.com.fiap.triagem.domain.model.Priority;
import br.com.fiap.triagem.domain.model.PriorityReview;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "priority_reviews")
public class PriorityReviewJpaEntity {
    @Id
    private UUID id;

    @Column(name = "encounter_id", nullable = false)
    private UUID encounterId;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_priority", nullable = false, length = 2)
    private Priority previousPriority;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_priority", nullable = false, length = 2)
    private Priority newPriority;

    @Column(name = "reviewer_reference", nullable = false, length = 100)
    private String reviewerReference;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(name = "reviewed_at", nullable = false)
    private Instant reviewedAt;

    protected PriorityReviewJpaEntity() {
    }

    public PriorityReviewJpaEntity(PriorityReview review) {
        id = review.id();
        encounterId = review.encounterId();
        previousPriority = review.previousPriority();
        newPriority = review.newPriority();
        reviewerReference = review.reviewerReference();
        reason = review.reason();
        reviewedAt = review.reviewedAt();
    }

    public PriorityReview toDomain() {
        return new PriorityReview(id, encounterId, previousPriority, newPriority,
                reviewerReference, reason, reviewedAt);
    }
}
