package com.vitorme.rename.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.vitorme.rename.core.model.TransactionEvent;
import com.vitorme.rename.infrastructure.persistence.entity.BaseEntity.MappingToEntity;
import com.vitorme.rename.infrastructure.persistence.entity.TransactionEventEntity;

@Mapper(componentModel = "spring")
public interface TransactionEventMapper {

    @MappingToEntity()
    TransactionEventEntity toEntity(TransactionEvent model);
    TransactionEvent toModel(TransactionEventEntity entity);

    @MappingToEntity
    List<TransactionEventEntity> toEntities(List<TransactionEvent> models);
    List<TransactionEvent> toModels(List<TransactionEventEntity> entities);

}
