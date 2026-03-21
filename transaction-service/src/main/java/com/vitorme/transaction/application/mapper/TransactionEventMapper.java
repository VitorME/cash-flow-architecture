package com.vitorme.transaction.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.vitorme.transaction.core.model.TransactionEvent;
import com.vitorme.transaction.infrastructure.persistence.entity.TransactionEventEntity;
import com.vitorme.transaction.infrastructure.persistence.entity.BaseEntity.MappingToEntity;

@Mapper(componentModel = "spring")
public interface TransactionEventMapper {

    @MappingToEntity()
    TransactionEventEntity toEntity(TransactionEvent model);
    TransactionEvent toModel(TransactionEventEntity entity);

    @MappingToEntity
    List<TransactionEventEntity> toEntities(List<TransactionEvent> models);
    List<TransactionEvent> toModels(List<TransactionEventEntity> entities);

}
