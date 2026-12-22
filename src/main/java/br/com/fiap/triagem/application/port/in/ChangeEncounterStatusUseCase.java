package br.com.fiap.triagem.application.port.in;

import br.com.fiap.triagem.domain.model.Encounter;
import br.com.fiap.triagem.domain.model.EncounterStatus;

import java.util.UUID;

public interface ChangeEncounterStatusUseCase {
    Encounter change(UUID encounterId, EncounterStatus status);
}
