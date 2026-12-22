package br.com.fiap.triagem.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PriorityReviewJpaRepository extends JpaRepository<PriorityReviewJpaEntity, UUID> {
    List<PriorityReviewJpaEntity> findAllByEncounterIdOrderByReviewedAtAsc(UUID encounterId);
}
