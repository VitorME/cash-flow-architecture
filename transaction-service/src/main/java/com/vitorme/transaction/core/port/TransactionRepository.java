package com.vitorme.transaction.core.port;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.vitorme.transaction.infrastructure.persistence.entity.TransactionEntity;

public interface TransactionRepository {

    // CRUD Defaults
    public TransactionEntity save(TransactionEntity entity);
    public Optional<TransactionEntity> findById(UUID id);
    public List<TransactionEntity> findAll();
    public Page<TransactionEntity> findAll(Pageable pageable);
    public void deleteById(UUID id);

}
