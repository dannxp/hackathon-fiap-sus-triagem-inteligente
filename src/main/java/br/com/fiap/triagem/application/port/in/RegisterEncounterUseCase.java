package br.com.fiap.triagem.application.port.in;

import br.com.fiap.triagem.domain.model.AssessmentSignal;
import br.com.fiap.triagem.domain.model.Encounter;

import java.util.Set;

public interface RegisterEncounterUseCase {
    Encounter register(Command command);

    record Command(String patientReference, String chiefComplaint, Set<AssessmentSignal> assessmentSignals) {
    }
}
