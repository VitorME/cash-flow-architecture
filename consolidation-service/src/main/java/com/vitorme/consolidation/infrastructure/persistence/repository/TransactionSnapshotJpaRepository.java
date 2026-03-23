package com.vitorme.consolidation.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vitorme.consolidation.core.port.TransactionSnapshotRepository;
import com.vitorme.consolidation.infrastructure.persistence.entity.TransactionSnapshotEntity;

@Repository
public interface TransactionSnapshotJpaRepository extends TransactionSnapshotRepository, JpaRepository<TransactionSnapshotEntity, UUID> {

}
