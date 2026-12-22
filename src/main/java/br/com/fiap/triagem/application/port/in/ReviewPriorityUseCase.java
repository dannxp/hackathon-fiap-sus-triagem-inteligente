package br.com.fiap.triagem.application.port.in;

import br.com.fiap.triagem.domain.model.Encounter;
import br.com.fiap.triagem.domain.model.Priority;

import java.util.UUID;

public interface ReviewPriorityUseCase {
    Encounter review(Command command);

    record Command(UUID encounterId, Priority priority, String reviewerReference, String reason) {
    }
}
