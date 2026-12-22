package br.com.fiap.triagem.application.service;

import br.com.fiap.triagem.application.port.in.ChangeEncounterStatusUseCase;
import br.com.fiap.triagem.application.port.in.GetEncounterUseCase;
import br.com.fiap.triagem.application.port.in.ListPriorityReviewsUseCase;
import br.com.fiap.triagem.application.port.in.ListQueueUseCase;
import br.com.fiap.triagem.application.port.in.RegisterEncounterUseCase;
import br.com.fiap.triagem.application.port.in.ReviewPriorityUseCase;
import br.com.fiap.triagem.application.port.out.EncounterNotFoundException;
import br.com.fiap.triagem.application.port.out.EncounterStore;
import br.com.fiap.triagem.application.port.out.PriorityReviewStore;
import br.com.fiap.triagem.domain.model.Encounter;
import br.com.fiap.triagem.domain.model.EncounterStatus;
import br.com.fiap.triagem.domain.model.PriorityReview;
import br.com.fiap.triagem.domain.service.DemoTriagePolicy;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class EncounterServices {
    private EncounterServices() {
    }

    public static final class Register implements RegisterEncounterUseCase {
        private final EncounterStore encounters;
        private final DemoTriagePolicy policy;
        private final Clock clock;

        public Register(EncounterStore encounters, DemoTriagePolicy policy, Clock clock) {
            this.encounters = encounters;
            this.policy = policy;
            this.clock = clock;
        }

        @Override
        public Encounter register(Command command) {
            var suggestion = policy.suggest(command.assessmentSignals());
            var encounter = Encounter.register(UUID.randomUUID(), command.patientReference(),
                    command.chiefComplaint(), suggestion, Instant.now(clock));
            return encounters.save(encounter);
        }
    }

    public static final class Get implements GetEncounterUseCase {
        private final EncounterStore encounters;

        public Get(EncounterStore encounters) {
            this.encounters = encounters;
        }

        @Override
        public Encounter get(UUID id) {
            return encounters.findById(id).orElseThrow(() -> new EncounterNotFoundException(id));
        }
    }

    public static final class ListWaiting implements ListQueueUseCase {
        private final EncounterStore encounters;

        public ListWaiting(EncounterStore encounters) {
            this.encounters = encounters;
        }

        @Override
        public List<Encounter> listWaiting() {
            return encounters.findQueue(EncounterStatus.WAITING);
        }
    }

    public static final class ReviewPriority implements ReviewPriorityUseCase {
        private final EncounterStore encounters;
        private final PriorityReviewStore reviews;
        private final Clock clock;

        public ReviewPriority(EncounterStore encounters, PriorityReviewStore reviews, Clock clock) {
            this.encounters = encounters;
            this.reviews = reviews;
            this.clock = clock;
        }

        @Override
        public Encounter review(Command command) {
            var current = encounters.findById(command.encounterId())
                    .orElseThrow(() -> new EncounterNotFoundException(command.encounterId()));
            var now = Instant.now(clock);
            var updated = current.changePriority(command.priority(), now);
            var review = new PriorityReview(UUID.randomUUID(), current.id(), current.priority(),
                    command.priority(), command.reviewerReference(), command.reason(), now);
            reviews.recordPriorityChange(updated, review);
            return updated;
        }
    }

    public static final class ChangeStatus implements ChangeEncounterStatusUseCase {
        private final EncounterStore encounters;
        private final Clock clock;

        public ChangeStatus(EncounterStore encounters, Clock clock) {
            this.encounters = encounters;
            this.clock = clock;
        }

        @Override
        public Encounter change(UUID encounterId, EncounterStatus status) {
            var current = encounters.findById(encounterId)
                    .orElseThrow(() -> new EncounterNotFoundException(encounterId));
            return encounters.save(current.changeStatus(status, Instant.now(clock)));
        }
    }

    public static final class ListReviews implements ListPriorityReviewsUseCase {
        private final EncounterStore encounters;
        private final PriorityReviewStore reviews;

        public ListReviews(EncounterStore encounters, PriorityReviewStore reviews) {
            this.encounters = encounters;
            this.reviews = reviews;
        }

        @Override
        public List<PriorityReview> list(UUID encounterId) {
            encounters.findById(encounterId)
                    .orElseThrow(() -> new EncounterNotFoundException(encounterId));
            return reviews.findByEncounterId(encounterId);
        }
    }
}
