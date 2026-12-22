package br.com.fiap.triagem.adapter.out.persistence;

import br.com.fiap.triagem.domain.model.EncounterStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EncounterJpaRepository extends JpaRepository<EncounterJpaEntity, UUID> {
    List<EncounterJpaEntity> findAllByStatusOrderByPriorityAscCreatedAtAsc(EncounterStatus status);
}
