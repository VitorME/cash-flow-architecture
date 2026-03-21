package com.vitorme.transaction.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.vitorme.transaction.core.model.Transaction;
import com.vitorme.transaction.infrastructure.persistence.entity.TransactionEntity;
import com.vitorme.transaction.infrastructure.persistence.entity.BaseEntity.MappingToEntity;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @MappingToEntity()
    TransactionEntity toEntity(Transaction model);
    Transaction toModel(TransactionEntity entity);

    @MappingToEntity
    List<TransactionEntity> toEntities(List<Transaction> models);
    List<Transaction> toModels(List<TransactionEntity> entities);

}
