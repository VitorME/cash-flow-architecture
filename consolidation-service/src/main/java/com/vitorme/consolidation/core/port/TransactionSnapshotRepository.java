package com.vitorme.consolidation.core.port;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;

import com.vitorme.consolidation.infrastructure.persistence.entity.TransactionSnapshotEntity;

public interface TransactionSnapshotRepository {

    // CRUD Defaults
    public TransactionSnapshotEntity save(TransactionSnapshotEntity entity);
    public Optional<TransactionSnapshotEntity> findById(UUID id);
    public List<TransactionSnapshotEntity> findAll();
    public Page<TransactionSnapshotEntity> findAll(Pageable pageable);
    public void deleteById(UUID id);

    public Optional<TransactionSnapshotEntity> findByTxId(UUID txId);
    public List<TransactionSnapshotEntity> findBySentAtBetween(Instant start, Instant end);

    @Modifying
    public void deleteByTxId(UUID txId);

}
