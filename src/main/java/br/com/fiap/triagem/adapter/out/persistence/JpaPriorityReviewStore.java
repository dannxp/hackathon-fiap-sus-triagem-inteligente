package br.com.fiap.triagem.adapter.out.persistence;

import br.com.fiap.triagem.application.port.out.PriorityReviewStore;
import br.com.fiap.triagem.domain.model.Encounter;
import br.com.fiap.triagem.domain.model.PriorityReview;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public class JpaPriorityReviewStore implements PriorityReviewStore {
    private final EncounterJpaRepository encounters;
    private final PriorityReviewJpaRepository reviews;

    public JpaPriorityReviewStore(EncounterJpaRepository encounters, PriorityReviewJpaRepository reviews) {
        this.encounters = encounters;
        this.reviews = reviews;
    }

    @Override
    @Transactional
    public void recordPriorityChange(Encounter encounter, PriorityReview review) {
        encounters.save(new EncounterJpaEntity(encounter));
        reviews.save(new PriorityReviewJpaEntity(review));
    }

    @Override
    public List<PriorityReview> findByEncounterId(UUID encounterId) {
        return reviews.findAllByEncounterIdOrderByReviewedAtAsc(encounterId)
                .stream()
                .map(PriorityReviewJpaEntity::toDomain)
                .toList();
    }
}
