package br.com.fiap.triagem.adapter.in.rest;

import br.com.fiap.triagem.application.port.in.ChangeEncounterStatusUseCase;
import br.com.fiap.triagem.application.port.in.GetEncounterUseCase;
import br.com.fiap.triagem.application.port.in.ListPriorityReviewsUseCase;
import br.com.fiap.triagem.application.port.in.ListQueueUseCase;
import br.com.fiap.triagem.application.port.in.RegisterEncounterUseCase;
import br.com.fiap.triagem.application.port.in.ReviewPriorityUseCase;
import br.com.fiap.triagem.domain.model.AssessmentSignal;
import br.com.fiap.triagem.domain.model.Encounter;
import br.com.fiap.triagem.domain.model.EncounterStatus;
import br.com.fiap.triagem.domain.model.Priority;
import br.com.fiap.triagem.domain.model.PriorityReview;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/atendimentos")
public class AtendimentoController {
    private final RegisterEncounterUseCase registerEncounter;
    private final GetEncounterUseCase getEncounter;
    private final ListQueueUseCase listQueue;
    private final ReviewPriorityUseCase reviewPriority;
    private final ChangeEncounterStatusUseCase changeStatus;
    private final ListPriorityReviewsUseCase listReviews;

    public AtendimentoController(
            RegisterEncounterUseCase registerEncounter,
            GetEncounterUseCase getEncounter,
            ListQueueUseCase listQueue,
            ReviewPriorityUseCase reviewPriority,
            ChangeEncounterStatusUseCase changeStatus,
            ListPriorityReviewsUseCase listReviews) {
        this.registerEncounter = registerEncounter;
        this.getEncounter = getEncounter;
        this.listQueue = listQueue;
        this.reviewPriority = reviewPriority;
        this.changeStatus = changeStatus;
        this.listReviews = listReviews;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AtendimentoResponse registrar(@Valid @RequestBody RegistrarAtendimentoRequest request) {
        var command = new RegisterEncounterUseCase.Command(
                request.referenciaPaciente(),
                request.queixaPrincipal(),
                request.sinaisAvaliacao().stream()
                        .map(SinalAvaliacao::paraDominio)
                        .collect(Collectors.toSet()));
        return AtendimentoResponse.from(registerEncounter.register(command));
    }

    @GetMapping("/fila")
    public List<AtendimentoResponse> consultarFila() {
        return listQueue.listWaiting().stream().map(AtendimentoResponse::from).toList();
    }

    @GetMapping("/fila/resumo")
    public ResumoFilaResponse resumirFila() {
        return ResumoFilaResponse.from(listQueue.listWaiting());
    }

    @GetMapping("/{id}")
    public AtendimentoResponse consultar(@PathVariable UUID id) {
        return AtendimentoResponse.from(getEncounter.get(id));
    }

    @PutMapping("/{id}/prioridade")
    public AtendimentoResponse revisarPrioridade(
            @PathVariable UUID id, @Valid @RequestBody RevisarPrioridadeRequest request) {
        var command = new ReviewPriorityUseCase.Command(
                id, request.prioridade(), request.referenciaProfissional(), request.motivo());
        return AtendimentoResponse.from(reviewPriority.review(command));
    }

    @PatchMapping("/{id}/situacao")
    public AtendimentoResponse atualizarSituacao(
            @PathVariable UUID id, @Valid @RequestBody AtualizarSituacaoRequest request) {
        return AtendimentoResponse.from(changeStatus.change(id, request.situacao().paraDominio()));
    }

    @GetMapping("/{id}/revisoes-prioridade")
    public List<RevisaoPrioridadeResponse> listarRevisoes(@PathVariable UUID id) {
        return listReviews.list(id).stream().map(RevisaoPrioridadeResponse::from).toList();
    }

    public record RegistrarAtendimentoRequest(
            @NotBlank @Size(max = 100) String referenciaPaciente,
            @NotBlank @Size(max = 1000) String queixaPrincipal,
            @NotNull Set<SinalAvaliacao> sinaisAvaliacao) {
    }

    public record RevisarPrioridadeRequest(
            @NotNull Priority prioridade,
            @NotBlank @Size(max = 100) String referenciaProfissional,
            @NotBlank @Size(max = 500) String motivo) {
    }

    public record AtualizarSituacaoRequest(@NotNull SituacaoAtendimento situacao) {
    }

    public record AtendimentoResponse(
            UUID id,
            String referenciaPaciente,
            String queixaPrincipal,
            Priority prioridadeSugerida,
            Priority prioridade,
            String justificativa,
            SituacaoAtendimento situacao,
            Instant criadoEm,
            Instant atualizadoEm) {
        static AtendimentoResponse from(Encounter encounter) {
            return new AtendimentoResponse(encounter.id(), encounter.patientReference(),
                    encounter.chiefComplaint(), encounter.suggestedPriority(), encounter.priority(),
                    encounter.rationale(), SituacaoAtendimento.deDominio(encounter.status()),
                    encounter.createdAt(), encounter.updatedAt());
        }
    }

    public record ResumoFilaResponse(
            int totalAguardando,
            Map<Priority, Integer> quantidadePorPrioridade) {
        static ResumoFilaResponse from(List<Encounter> waiting) {
            var counts = new EnumMap<Priority, Integer>(Priority.class);
            for (Priority priority : Priority.values()) {
                counts.put(priority, 0);
            }
            waiting.forEach(encounter -> counts.merge(encounter.priority(), 1, Integer::sum));
            return new ResumoFilaResponse(waiting.size(), counts);
        }
    }

    public record RevisaoPrioridadeResponse(
            UUID id,
            UUID atendimentoId,
            Priority prioridadeAnterior,
            Priority novaPrioridade,
            String referenciaProfissional,
            String motivo,
            Instant revisadoEm) {
        static RevisaoPrioridadeResponse from(PriorityReview review) {
            return new RevisaoPrioridadeResponse(review.id(), review.encounterId(), review.previousPriority(),
                    review.newPriority(), review.reviewerReference(), review.reason(), review.reviewedAt());
        }
    }

    public enum SinalAvaliacao {
        REVISAR_IMEDIATAMENTE(AssessmentSignal.IMMEDIATE_REVIEW),
        REVISAR_PRIORIDADE(AssessmentSignal.PRIORITY_REVIEW);

        private final AssessmentSignal sinal;

        SinalAvaliacao(AssessmentSignal sinal) {
            this.sinal = sinal;
        }

        AssessmentSignal paraDominio() {
            return sinal;
        }
    }

    public enum SituacaoAtendimento {
        AGUARDANDO(EncounterStatus.WAITING),
        EM_ATENDIMENTO(EncounterStatus.IN_SERVICE),
        CONCLUIDO(EncounterStatus.COMPLETED);

        private final EncounterStatus situacao;

        SituacaoAtendimento(EncounterStatus situacao) {
            this.situacao = situacao;
        }

        EncounterStatus paraDominio() {
            return situacao;
        }

        static SituacaoAtendimento deDominio(EncounterStatus situacao) {
            return switch (situacao) {
                case WAITING -> AGUARDANDO;
                case IN_SERVICE -> EM_ATENDIMENTO;
                case COMPLETED -> CONCLUIDO;
            };
        }
    }
}
