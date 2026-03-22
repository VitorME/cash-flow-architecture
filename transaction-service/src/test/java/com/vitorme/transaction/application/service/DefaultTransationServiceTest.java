package com.vitorme.transaction.application.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import com.vitorme.transaction.application.mapper.TransactionMapper;
import com.vitorme.transaction.application.exception.ResourceAlreadyExistsException;
import com.vitorme.transaction.core.model.Transaction;
import com.vitorme.transaction.core.model.TransactionType;
import com.vitorme.transaction.core.port.TransactionRepository;
import com.vitorme.transaction.core.service.TransactionEventService;
import com.vitorme.transaction.infrastructure.persistence.entity.TransactionEntity;

@ExtendWith(MockitoExtension.class)
class DefaultTransationServiceTest {

    @Mock
    private TransactionMapper mapper;

    @Mock
    private TransactionRepository repository;

    @Mock
    private TransactionEventService eventService;

    @InjectMocks
    private DefaultTransationService service;

    private UUID id;
    private Transaction model;
    private TransactionEntity entity;

    @BeforeEach
    void setup() {
        id = UUID.randomUUID();

        model = new Transaction();
        model.setId(id);
        model.setDescription("test");
        model.setType(TransactionType.CREDIT);
        model.setAmount(100.0);
        model.setSentAt(Instant.now());

        entity = new TransactionEntity();
        entity.setId(id);
        entity.setDescription("test");
        entity.setType(TransactionType.CREDIT);
        entity.setAmount(BigDecimal.valueOf(100));
        entity.setSentAt(model.getSentAt());
    }

    // FIND

    @Test
    void shouldReturnPagedTransactions() {
        Page<TransactionEntity> page = new PageImpl<>(List.of(entity));

        when(repository.findAll(any(Pageable.class)))
            .thenReturn(page);

        when(mapper.toModel(entity))
            .thenReturn(model);

        List<Transaction> result = service.find(0, 10);

        assertEquals(1, result.size());
        verify(repository).findAll(any(Pageable.class));
    }

    // GET

    @Test
    void shouldReturnTransaction_whenExists() {
        when(repository.findById(id))
            .thenReturn(Optional.of(entity));

        when(mapper.toModel(entity))
            .thenReturn(model);

        Transaction result = service.get(id);

        assertEquals(id, result.getId());
    }

    @Test
    void shouldThrow_whenNotFound() {
        when(repository.findById(id))
            .thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> service.get(id));
    }

    // CREATE

    @Test
    void shouldCreateTransaction_whenValid() {
        when(mapper.toEntity(any()))
            .thenReturn(entity);

        when(repository.save(any()))
            .thenReturn(entity);

        when(mapper.toModel(entity))
            .thenReturn(model);

        Transaction result = service.create(model);

        assertNotNull(result);
        verify(repository).save(any());
        verify(eventService).transactionCreated(any());
    }

    @Test
    void shouldGenerateId_whenNull() {
        model.setId(null);

        when(mapper.toEntity(any()))
            .thenReturn(entity);

        when(repository.save(any()))
            .thenReturn(entity);

        when(mapper.toModel(entity))
            .thenReturn(model);

        Transaction result = service.create(model);

        assertNotNull(result.getId());
    }

    @Test
    void shouldThrow_whenAlreadyExists() {
        when(repository.findById(id))
            .thenReturn(Optional.of(entity));

        assertThrows(ResourceAlreadyExistsException.class,
            () -> service.create(model));
    }

    @Test
    void shouldSetSentAt_whenNull() {
        model.setSentAt(null);

        when(mapper.toEntity(any()))
            .thenReturn(entity);

        when(repository.save(any()))
            .thenReturn(entity);

        when(mapper.toModel(entity))
            .thenReturn(model);

        Transaction result = service.create(model);

        assertNotNull(result.getSentAt());
    }

    // UPDATE

    @Test
    void shouldUpdateTransaction_whenExists() {
        when(repository.findById(id))
            .thenReturn(Optional.of(entity));

        when(mapper.toEntity(model))
            .thenReturn(entity);

        when(repository.save(entity))
            .thenReturn(entity);

        when(mapper.toModel(entity))
            .thenReturn(model);

        Transaction result = service.update(model);

        assertNotNull(result);
        verify(repository).save(entity);
        verify(eventService).transactionUpdated(any());
    }

    @Test
    void shouldThrow_whenUpdatingNonExisting() {
        when(repository.findById(id))
            .thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> service.update(model));
    }

    // DELETE

    @Test
    void shouldDeleteTransaction() {
        service.delete(id);

        verify(repository).deleteById(id);
        verify(eventService).transactionDeleted(id);
    }

}
