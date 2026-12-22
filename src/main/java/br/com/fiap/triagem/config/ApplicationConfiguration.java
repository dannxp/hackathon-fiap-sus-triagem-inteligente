package br.com.fiap.triagem.config;

import br.com.fiap.triagem.application.port.in.ChangeEncounterStatusUseCase;
import br.com.fiap.triagem.application.port.in.GetEncounterUseCase;
import br.com.fiap.triagem.application.port.in.ListPriorityReviewsUseCase;
import br.com.fiap.triagem.application.port.in.ListQueueUseCase;
import br.com.fiap.triagem.application.port.in.RegisterEncounterUseCase;
import br.com.fiap.triagem.application.port.in.ReviewPriorityUseCase;
import br.com.fiap.triagem.application.port.out.EncounterStore;
import br.com.fiap.triagem.application.port.out.PriorityReviewStore;
import br.com.fiap.triagem.application.service.EncounterServices;
import br.com.fiap.triagem.domain.service.DemoTriagePolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ApplicationConfiguration {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    DemoTriagePolicy demoTriagePolicy() {
        return new DemoTriagePolicy();
    }

    @Bean
    RegisterEncounterUseCase registerEncounterUseCase(
            EncounterStore encounters, DemoTriagePolicy policy, Clock clock) {
        return new EncounterServices.Register(encounters, policy, clock);
    }

    @Bean
    GetEncounterUseCase getEncounterUseCase(EncounterStore encounters) {
        return new EncounterServices.Get(encounters);
    }

    @Bean
    ListQueueUseCase listQueueUseCase(EncounterStore encounters) {
        return new EncounterServices.ListWaiting(encounters);
    }

    @Bean
    ReviewPriorityUseCase reviewPriorityUseCase(
            EncounterStore encounters, PriorityReviewStore reviews, Clock clock) {
        return new EncounterServices.ReviewPriority(encounters, reviews, clock);
    }

    @Bean
    ChangeEncounterStatusUseCase changeEncounterStatusUseCase(EncounterStore encounters, Clock clock) {
        return new EncounterServices.ChangeStatus(encounters, clock);
    }

    @Bean
    ListPriorityReviewsUseCase listPriorityReviewsUseCase(
            EncounterStore encounters, PriorityReviewStore reviews) {
        return new EncounterServices.ListReviews(encounters, reviews);
    }
}
