package br.com.fiap.triagem.adapter.out.persistence;

import br.com.fiap.triagem.application.port.out.EncounterStore;
import br.com.fiap.triagem.domain.model.Encounter;
import br.com.fiap.triagem.domain.model.EncounterStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaEncounterStore implements EncounterStore {
    private final EncounterJpaRepository repository;

    public JpaEncounterStore(EncounterJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Encounter save(Encounter encounter) {
        return repository.save(new EncounterJpaEntity(encounter)).toDomain();
    }

    @Override
    public Optional<Encounter> findById(UUID id) {
        return repository.findById(id).map(EncounterJpaEntity::toDomain);
    }

    @Override
    public List<Encounter> findQueue(EncounterStatus status) {
        return repository.findAllByStatusOrderByPriorityAscCreatedAtAsc(status)
                .stream()
                .map(EncounterJpaEntity::toDomain)
                .toList();
    }
}
