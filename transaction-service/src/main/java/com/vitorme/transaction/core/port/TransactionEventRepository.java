package com.vitorme.transaction.core.port;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.vitorme.transaction.core.model.TransactionEvent.EventStatus;
import com.vitorme.transaction.infrastructure.persistence.entity.TransactionEventEntity;

public interface TransactionEventRepository {

    // CRUD Defaults
    public TransactionEventEntity save(TransactionEventEntity entity);
    public Optional<TransactionEventEntity> findById(UUID id);
    public List<TransactionEventEntity> findAll();
    public Page<TransactionEventEntity> findAll(Pageable pageable);
    public void deleteById(UUID id);

    public Page<TransactionEventEntity> findByStatus(EventStatus status, Pageable pageable);

}
