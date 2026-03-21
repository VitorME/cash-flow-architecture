package com.vitorme.rename.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vitorme.rename.core.port.TransactionRepository;
import com.vitorme.rename.infrastructure.persistence.entity.TransactionEntity;

@Repository
public interface TransactionJpaRepository extends TransactionRepository, JpaRepository<TransactionEntity, UUID> {

}
