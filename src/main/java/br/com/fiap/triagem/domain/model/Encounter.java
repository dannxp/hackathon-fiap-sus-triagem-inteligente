package br.com.fiap.triagem.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Encounter(
        UUID id,
        String patientReference,
        String chiefComplaint,
        Priority suggestedPriority,
        Priority priority,
        String rationale,
        EncounterStatus status,
        Instant createdAt,
        Instant updatedAt) {

    public Encounter {
        Objects.requireNonNull(id);
        Objects.requireNonNull(suggestedPriority);
        Objects.requireNonNull(priority);
        Objects.requireNonNull(status);
        Objects.requireNonNull(createdAt);
        Objects.requireNonNull(updatedAt);
    }

    public static Encounter register(
            UUID id,
            String patientReference,
            String chiefComplaint,
            TriageSuggestion suggestion,
            Instant now) {
        return new Encounter(
                id,
                patientReference,
                chiefComplaint,
                suggestion.priority(),
                suggestion.priority(),
                suggestion.rationale(),
                EncounterStatus.WAITING,
                now,
                now);
    }

    public Encounter changePriority(Priority newPriority, Instant now) {
        return new Encounter(id, patientReference, chiefComplaint, suggestedPriority,
                newPriority, rationale, status, createdAt, now);
    }

    public Encounter changeStatus(EncounterStatus newStatus, Instant now) {
        Objects.requireNonNull(newStatus);
        boolean validTransition = (status == EncounterStatus.WAITING && newStatus == EncounterStatus.IN_SERVICE)
                || (status == EncounterStatus.IN_SERVICE && newStatus == EncounterStatus.COMPLETED)
                || status == newStatus;
        if (!validTransition) {
            throw new InvalidEncounterTransitionException(status, newStatus);
        }
        return new Encounter(id, patientReference, chiefComplaint, suggestedPriority,
                priority, rationale, newStatus, createdAt, now);
    }
}
