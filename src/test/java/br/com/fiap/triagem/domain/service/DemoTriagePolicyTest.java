package br.com.fiap.triagem.domain.service;

import br.com.fiap.triagem.domain.model.AssessmentSignal;
import br.com.fiap.triagem.domain.model.Priority;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DemoTriagePolicyTest {
    private final DemoTriagePolicy policy = new DemoTriagePolicy();

    @Test
    void immediateReviewTakesPrecedenceAndExplainsThatProfessionalConfirmationIsRequired() {
        var suggestion = policy.suggest(Set.of(
                AssessmentSignal.IMMEDIATE_REVIEW,
                AssessmentSignal.PRIORITY_REVIEW));

        assertThat(suggestion.priority()).isEqualTo(Priority.P1);
        assertThat(suggestion.rationale()).contains("confirmar prioridade com profissional");
    }

    @Test
    void noSignalsProducesRoutineDemoPriorityAndRequiresProfessionalAssessment() {
        var suggestion = policy.suggest(Set.of());

        assertThat(suggestion.priority()).isEqualTo(Priority.P3);
        assertThat(suggestion.rationale()).contains("avaliação profissional obrigatória");
    }

    @Test
    void prioritySignalProducesMiddleDemoPriority() {
        var suggestion = policy.suggest(Set.of(AssessmentSignal.PRIORITY_REVIEW));

        assertThat(suggestion.priority()).isEqualTo(Priority.P2);
    }
}
