package br.com.fiap.triagem.application.port.out;

import br.com.fiap.triagem.domain.model.Encounter;
import br.com.fiap.triagem.domain.model.EncounterStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EncounterStore {
    Encounter save(Encounter encounter);

    Optional<Encounter> findById(UUID id);

    List<Encounter> findQueue(EncounterStatus status);
}
