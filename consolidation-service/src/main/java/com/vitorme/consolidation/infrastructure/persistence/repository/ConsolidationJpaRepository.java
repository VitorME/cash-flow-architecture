package com.vitorme.consolidation.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vitorme.consolidation.core.port.ConsolidationRepository;
import com.vitorme.consolidation.infrastructure.persistence.entity.ConsolidationEntity;

@Repository
public interface ConsolidationJpaRepository extends ConsolidationRepository, JpaRepository<ConsolidationEntity, UUID> {

}
