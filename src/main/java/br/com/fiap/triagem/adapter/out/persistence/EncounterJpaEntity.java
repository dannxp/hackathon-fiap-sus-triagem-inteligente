package br.com.fiap.triagem.adapter.out.persistence;

import br.com.fiap.triagem.domain.model.Encounter;
import br.com.fiap.triagem.domain.model.EncounterStatus;
import br.com.fiap.triagem.domain.model.Priority;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "encounters")
public class EncounterJpaEntity {
    @Id
    private UUID id;

    @Column(name = "patient_reference", nullable = false, length = 100)
    private String patientReference;

    @Column(name = "chief_complaint", nullable = false, length = 1000)
    private String chiefComplaint;

    @Enumerated(EnumType.STRING)
    @Column(name = "suggested_priority", nullable = false, length = 2)
    private Priority suggestedPriority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    private Priority priority;

    @Column(nullable = false, length = 300)
    private String rationale;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EncounterStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected EncounterJpaEntity() {
    }

    public EncounterJpaEntity(Encounter encounter) {
        this.id = encounter.id();
        this.patientReference = encounter.patientReference();
        this.chiefComplaint = encounter.chiefComplaint();
        this.suggestedPriority = encounter.suggestedPriority();
        this.priority = encounter.priority();
        this.rationale = encounter.rationale();
        this.status = encounter.status();
        this.createdAt = encounter.createdAt();
        this.updatedAt = encounter.updatedAt();
    }

    public Encounter toDomain() {
        return new Encounter(id, patientReference, chiefComplaint, suggestedPriority,
                priority, rationale, status, createdAt, updatedAt);
    }
}
