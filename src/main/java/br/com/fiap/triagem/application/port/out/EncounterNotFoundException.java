package br.com.fiap.triagem.application.port.out;

import java.util.UUID;

public class EncounterNotFoundException extends RuntimeException {
    public EncounterNotFoundException(UUID id) {
        super("Atendimento não encontrado: " + id);
    }
}
