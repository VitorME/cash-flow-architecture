package com.vitorme.transaction.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vitorme.transaction.core.port.TransactionEventRepository;
import com.vitorme.transaction.infrastructure.persistence.entity.TransactionEventEntity;

@Repository
public interface TransactionEventJpaRepository extends TransactionEventRepository, JpaRepository<TransactionEventEntity, UUID> {

}
