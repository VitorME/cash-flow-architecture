package com.vitorme.transaction.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vitorme.transaction.core.port.TransactionRepository;
import com.vitorme.transaction.infrastructure.persistence.entity.TransactionEntity;

@Repository
public interface TransactionJpaRepository extends TransactionRepository, JpaRepository<TransactionEntity, UUID> {

}
