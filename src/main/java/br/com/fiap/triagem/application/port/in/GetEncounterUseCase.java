package br.com.fiap.triagem.application.port.in;

import br.com.fiap.triagem.domain.model.Encounter;

import java.util.UUID;

public interface GetEncounterUseCase {
    Encounter get(UUID id);
}
