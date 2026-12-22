package br.com.fiap.triagem.application.port.out;

import br.com.fiap.triagem.domain.model.Encounter;
import br.com.fiap.triagem.domain.model.PriorityReview;

import java.util.List;
import java.util.UUID;

public interface PriorityReviewStore {
    void recordPriorityChange(Encounter encounter, PriorityReview review);

    List<PriorityReview> findByEncounterId(UUID encounterId);
}
