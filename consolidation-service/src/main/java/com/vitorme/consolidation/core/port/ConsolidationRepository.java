package com.vitorme.consolidation.core.port;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.vitorme.consolidation.infrastructure.persistence.entity.ConsolidationEntity;

public interface ConsolidationRepository {

    // CRUD Defaults
    public ConsolidationEntity save(ConsolidationEntity entity);
    public Optional<ConsolidationEntity> findById(UUID id);
    public List<ConsolidationEntity> findAll();
    public Page<ConsolidationEntity> findAll(Pageable pageable);
    public void deleteById(UUID id);

    public Optional<ConsolidationEntity> findByDate(LocalDate date);

}
