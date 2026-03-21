package com.vitorme.rename.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.vitorme.rename.core.model.Transaction;
import com.vitorme.rename.infrastructure.persistence.entity.TransactionEntity;
import com.vitorme.rename.infrastructure.persistence.entity.BaseEntity.MappingToEntity;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @MappingToEntity()
    TransactionEntity toEntity(Transaction model);
    Transaction toModel(TransactionEntity entity);

    @MappingToEntity
    List<TransactionEntity> toEntities(List<Transaction> models);
    List<Transaction> toModels(List<TransactionEntity> entities);

}
