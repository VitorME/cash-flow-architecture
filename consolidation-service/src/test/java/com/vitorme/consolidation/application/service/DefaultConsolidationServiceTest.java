package com.vitorme.consolidation.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.vitorme.consolidation.application.mapper.ConsolidationMapper;
import com.vitorme.consolidation.application.mapper.TransactionSnapshotMapper;
import com.vitorme.consolidation.core.model.Consolidation;
import com.vitorme.consolidation.core.model.TransactionEvent;
import com.vitorme.consolidation.core.model.TransactionSnapshot;
import com.vitorme.consolidation.core.model.TransactionType;
import com.vitorme.consolidation.core.port.ConsolidationRepository;
import com.vitorme.consolidation.core.port.TransactionSnapshotRepository;
import com.vitorme.consolidation.infrastructure.persistence.entity.ConsolidationEntity;
import com.vitorme.consolidation.infrastructure.persistence.entity.TransactionSnapshotEntity;

@ExtendWith(MockitoExtension.class)
class DefaultConsolidationServiceTest {

    @Mock
    private ConsolidationRepository consolidationRepository;

    @Mock
    private TransactionSnapshotRepository txnSnapRepository;

    @Mock
    private ConsolidationMapper consolidationMapper;

    @Mock
    private TransactionSnapshotMapper txnSnapMapper;

    @InjectMocks
    private DefaultConsolidationService service;

    // GET

    @Test
    void shouldThrowException_whenDateIsFuture() {
        LocalDate future = LocalDate.now().plusDays(1);

        assertThrows(IllegalArgumentException.class,
            () -> service.get(future));
    }

    @Test
    void shouldReturnConsolidationFromRepository_whenPastAndExists() {
        LocalDate date = LocalDate.now().minusDays(1);

        ConsolidationEntity entity = new ConsolidationEntity();
        Consolidation expected = new Consolidation();

        when(consolidationRepository.findByDate(date))
            .thenReturn(Optional.of(entity));

        when(consolidationMapper.toModel(entity))
            .thenReturn(expected);

        Consolidation result = service.get(date);

        assertEquals(expected, result);
        verify(consolidationRepository).findByDate(date);
        verify(consolidationMapper).toModel(entity);
    }

    @Test
    void shouldBuildAndSave_whenPastAndNotExists() {
        LocalDate date = LocalDate.now().minusDays(1);

        when(consolidationRepository.findByDate(date))
            .thenReturn(Optional.empty());

        when(txnSnapRepository.findBySentAtBetween(any(), any()))
            .thenReturn(List.of());

        when(txnSnapMapper.toModels(any()))
            .thenReturn(List.of());

        when(txnSnapMapper.toDtos(any()))
            .thenReturn(List.of());

        ConsolidationEntity entity = new ConsolidationEntity();

        when(consolidationMapper.toEntity(any()))
            .thenReturn(entity);

        Consolidation result = service.get(date);

        assertNotNull(result);
        verify(consolidationRepository).save(entity);
    }

    // UPDATE TRANSACTION

    @Test
    void shouldCreateSnapshot_whenNotExists() {
        UUID txId = UUID.randomUUID();

        TransactionEvent event = new TransactionEvent();
        event.setTxId(txId);

        TransactionSnapshot snapshot = new TransactionSnapshot();
        snapshot.setTxId(txId);

        TransactionSnapshotEntity entity = new TransactionSnapshotEntity();

        when(txnSnapMapper.toModel(event))
            .thenReturn(snapshot);

        when(txnSnapRepository.findByTxId(txId))
            .thenReturn(Optional.empty());

        when(txnSnapMapper.toEntity(snapshot))
            .thenReturn(entity);

        service.updateTransaction(event);

        verify(txnSnapRepository).save(entity);
        assertNotNull(entity.getId());
    }

    @Test
    void shouldUpdateSnapshot_whenExists() {
        UUID txId = UUID.randomUUID();

        TransactionEvent event = new TransactionEvent();
        event.setTxId(txId);
        event.setDescription("updated");

        TransactionSnapshot snapshot = new TransactionSnapshot();
        snapshot.setTxId(txId);
        snapshot.setDescription("updated");

        TransactionSnapshotEntity existing = new TransactionSnapshotEntity();
        existing.setId(UUID.randomUUID());

        TransactionSnapshotEntity mapped = new TransactionSnapshotEntity();

        when(txnSnapMapper.toModel(event))
            .thenReturn(snapshot);

        when(txnSnapRepository.findByTxId(txId))
            .thenReturn(Optional.of(existing));

        when(txnSnapMapper.toEntity(snapshot))
            .thenReturn(mapped);

        service.updateTransaction(event);

        verify(txnSnapRepository).save(mapped);
        assertEquals(existing.getId(), mapped.getId());
    }

    // CONSOLIDATE

    @Test
    void shouldCalculateBalanceCorrectly() {
        LocalDate date = LocalDate.now();

        TransactionSnapshotEntity entity = new TransactionSnapshotEntity();
        entity.setAmount(BigDecimal.valueOf(100));
        entity.setTxType(TransactionType.CREDIT);
        entity.setSentAt(Instant.now());

        when(txnSnapRepository.findBySentAtBetween(any(), any()))
            .thenReturn(List.of(entity));

        TransactionSnapshot snapshot = new TransactionSnapshot();
        snapshot.setAmount(BigDecimal.valueOf(100));
        snapshot.setTxType(TransactionType.CREDIT);

        when(txnSnapMapper.toModels(any()))
            .thenReturn(List.of(snapshot));

        when(txnSnapMapper.toDtos(any()))
            .thenReturn(List.of());

        when(consolidationRepository.findByDate(date.minusDays(1)))
            .thenReturn(Optional.empty());

        Consolidation result = service.consolidate(date);

        assertEquals(100.0, result.getFinalBalance());
        assertEquals(0.0, result.getPreviousBalance());
    }

    // CLOSE LAST DAY

    @Test
    void shouldNotClose_ifAlreadyExists() {
        LocalDate yesterday = LocalDate.now().minusDays(1);

        when(consolidationRepository.findByDate(yesterday))
            .thenReturn(Optional.of(new ConsolidationEntity()));

        service.closeLastDay();

        verify(consolidationRepository, never()).save(any());
    }

}