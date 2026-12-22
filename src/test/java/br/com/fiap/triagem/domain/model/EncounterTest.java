package br.com.fiap.triagem.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EncounterTest {
    @Test
    void onlyAllowsWaitingToInServiceAndInServiceToCompletedTransitions() {
        var now = Instant.parse("2026-01-01T10:00:00Z");
        var encounter = Encounter.register(UUID.randomUUID(), "demo-1", "queixa fictícia",
                new TriageSuggestion(Priority.P2, "demonstração"), now);

        var inService = encounter.changeStatus(EncounterStatus.IN_SERVICE, now.plusSeconds(5));
        var completed = inService.changeStatus(EncounterStatus.COMPLETED, now.plusSeconds(10));

        assertThat(completed.status()).isEqualTo(EncounterStatus.COMPLETED);
        assertThatThrownBy(() -> completed.changeStatus(EncounterStatus.WAITING, now.plusSeconds(15)))
                .isInstanceOf(InvalidEncounterTransitionException.class);
    }
}
