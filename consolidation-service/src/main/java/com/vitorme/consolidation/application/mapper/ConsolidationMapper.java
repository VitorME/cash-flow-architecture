package com.vitorme.consolidation.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.vitorme.consolidation.core.model.Consolidation;
import com.vitorme.consolidation.infrastructure.persistence.entity.BaseEntity.MappingToEntity;
import com.vitorme.consolidation.infrastructure.persistence.entity.ConsolidationEntity;

@Mapper(componentModel = "spring", uses = { TransactionSnapshotMapper.class })
public interface ConsolidationMapper {

    @MappingToEntity()
    ConsolidationEntity toEntity(Consolidation model);

    Consolidation toModel(ConsolidationEntity entity);

    @MappingToEntity
    List<ConsolidationEntity> toEntities(List<Consolidation> models);

    List<Consolidation> toModels(List<ConsolidationEntity> entities);

}
