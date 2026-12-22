package br.com.fiap.triagem.domain.service;

import br.com.fiap.triagem.domain.model.AssessmentSignal;
import br.com.fiap.triagem.domain.model.Priority;
import br.com.fiap.triagem.domain.model.TriageSuggestion;

import java.util.Set;

public class DemoTriagePolicy {
    public TriageSuggestion suggest(Set<AssessmentSignal> signals) {
        if (signals.contains(AssessmentSignal.IMMEDIATE_REVIEW)) {
            return new TriageSuggestion(Priority.P1,
                    "Sinal de avaliação imediata informado; confirmar prioridade com profissional.");
        }
        if (signals.contains(AssessmentSignal.PRIORITY_REVIEW)) {
            return new TriageSuggestion(Priority.P2,
                    "Sinal de avaliação prioritária informado; confirmar prioridade com profissional.");
        }
        return new TriageSuggestion(Priority.P3,
                "Nenhum sinal demonstrativo de prioridade informado; avaliação profissional obrigatória.");
    }
}
