package com.vitorme.rename.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vitorme.rename.core.port.TransactionEventRepository;
import com.vitorme.rename.infrastructure.persistence.entity.TransactionEventEntity;

@Repository
public interface TransactionEventJpaRepository extends TransactionEventRepository, JpaRepository<TransactionEventEntity, UUID> {

}
