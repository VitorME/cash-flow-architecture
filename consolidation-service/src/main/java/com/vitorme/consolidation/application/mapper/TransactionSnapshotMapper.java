package com.vitorme.consolidation.application.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.vitorme.consolidation.core.model.Transaction;
import com.vitorme.consolidation.core.model.TransactionEvent;
import com.vitorme.consolidation.core.model.TransactionSnapshot;
import com.vitorme.consolidation.infrastructure.persistence.entity.BaseEntity.MappingToEntity;
import com.vitorme.consolidation.infrastructure.persistence.entity.TransactionSnapshotEntity;

@Mapper(componentModel = "spring")
public interface TransactionSnapshotMapper {

    @MappingToEntity()
    TransactionSnapshotEntity toEntity(TransactionSnapshot model);
    TransactionSnapshot toModel(TransactionSnapshotEntity entity);

    @MappingToEntity
    List<TransactionSnapshotEntity> toEntities(List<TransactionSnapshot> models);
    List<TransactionSnapshot> toModels(List<TransactionSnapshotEntity> entities);

    // DTO Mappings

    TransactionSnapshot toModel(TransactionEvent eventDto);

    @Mapping(target = "id", source = "txId")
    @Mapping(target = "type", source = "txType")
    Transaction toDto(TransactionSnapshot model);
    List<Transaction> toDtos(List<TransactionSnapshot> model);

    @Mapping(target = "txId", source = "id")
    @Mapping(target = "txType", source = "type")
    TransactionSnapshot toSnapshot(Transaction tx);
    List<TransactionSnapshot> toSnapshots(List<Transaction> txs);

}
