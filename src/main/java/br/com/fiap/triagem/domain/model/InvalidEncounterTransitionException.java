package br.com.fiap.triagem.domain.model;

public class InvalidEncounterTransitionException extends RuntimeException {
    public InvalidEncounterTransitionException(EncounterStatus current, EncounterStatus requested) {
        super("Transição de atendimento inválida: " + current + " -> " + requested);
    }
}
