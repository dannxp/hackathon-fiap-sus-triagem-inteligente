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
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/encounters")
public class EncounterController {
    private final RegisterEncounterUseCase registerEncounter;
    private final GetEncounterUseCase getEncounter;
    private final ListQueueUseCase listQueue;
    private final ReviewPriorityUseCase reviewPriority;
    private final ChangeEncounterStatusUseCase changeStatus;
    private final ListPriorityReviewsUseCase listReviews;

    public EncounterController(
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
    public EncounterResponse register(@Valid @RequestBody RegisterEncounterRequest request) {
        var command = new RegisterEncounterUseCase.Command(
                request.patientReference(), request.chiefComplaint(), request.assessmentSignals());
        return EncounterResponse.from(registerEncounter.register(command));
    }

    @GetMapping("/queue")
    public List<EncounterResponse> queue() {
        return listQueue.listWaiting().stream().map(EncounterResponse::from).toList();
    }

    @GetMapping("/{id}")
    public EncounterResponse get(@PathVariable UUID id) {
        return EncounterResponse.from(getEncounter.get(id));
    }

    @PutMapping("/{id}/priority")
    public EncounterResponse reviewPriority(
            @PathVariable UUID id, @Valid @RequestBody ReviewPriorityRequest request) {
        var command = new ReviewPriorityUseCase.Command(
                id, request.priority(), request.reviewerReference(), request.reason());
        return EncounterResponse.from(reviewPriority.review(command));
    }

    @PatchMapping("/{id}/status")
    public EncounterResponse changeStatus(
            @PathVariable UUID id, @Valid @RequestBody ChangeStatusRequest request) {
        return EncounterResponse.from(changeStatus.change(id, request.status()));
    }

    @GetMapping("/{id}/priority-reviews")
    public List<PriorityReviewResponse> reviews(@PathVariable UUID id) {
        return listReviews.list(id).stream().map(PriorityReviewResponse::from).toList();
    }

    public record RegisterEncounterRequest(
            @NotBlank @Size(max = 100) String patientReference,
            @NotBlank @Size(max = 1000) String chiefComplaint,
            @NotNull Set<AssessmentSignal> assessmentSignals) {
    }

    public record ReviewPriorityRequest(
            @NotNull Priority priority,
            @NotBlank @Size(max = 100) String reviewerReference,
            @NotBlank @Size(max = 500) String reason) {
    }

    public record ChangeStatusRequest(@NotNull EncounterStatus status) {
    }

    public record EncounterResponse(
            UUID id,
            String patientReference,
            String chiefComplaint,
            Priority suggestedPriority,
            Priority priority,
            String rationale,
            EncounterStatus status,
            Instant createdAt,
            Instant updatedAt) {
        static EncounterResponse from(Encounter encounter) {
            return new EncounterResponse(encounter.id(), encounter.patientReference(),
                    encounter.chiefComplaint(), encounter.suggestedPriority(), encounter.priority(),
                    encounter.rationale(), encounter.status(), encounter.createdAt(), encounter.updatedAt());
        }
    }

    public record PriorityReviewResponse(
            UUID id,
            UUID encounterId,
            Priority previousPriority,
            Priority newPriority,
            String reviewerReference,
            String reason,
            Instant reviewedAt) {
        static PriorityReviewResponse from(PriorityReview review) {
            return new PriorityReviewResponse(review.id(), review.encounterId(), review.previousPriority(),
                    review.newPriority(), review.reviewerReference(), review.reason(), review.reviewedAt());
        }
    }
}
