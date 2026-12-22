package br.com.fiap.triagem.application.port.in;

import br.com.fiap.triagem.domain.model.PriorityReview;

import java.util.List;
import java.util.UUID;

public interface ListPriorityReviewsUseCase {
    List<PriorityReview> list(UUID encounterId);
}
