package com.vitorme.transaction.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.util.ReflectionTestUtils;

import com.vitorme.transaction.application.mapper.TransactionEventMapper;
import com.vitorme.transaction.core.model.Transaction;
import com.vitorme.transaction.core.model.TransactionEvent;
import com.vitorme.transaction.core.model.TransactionType;
import com.vitorme.transaction.core.port.TransactionEventRepository;
import com.vitorme.transaction.core.port.TransactionNotifier;
import com.vitorme.transaction.infrastructure.persistence.entity.TransactionEventEntity;

@ExtendWith(MockitoExtension.class)
class TransactionSimpleEventServiceTest {

    @Mock
    private TransactionNotifier notifier;

    @Mock
    private TransactionEventMapper mapper;

    @Mock
    private TransactionEventRepository repository;

    @InjectMocks
    private TransactionSimpleEventService service;

    private Transaction model;
    private TransactionEvent event;
    private TransactionEventEntity entity;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(service, "retryBatchSize", 50);
        ReflectionTestUtils.setField(service, "retryTimeout", 300);

        model = new Transaction();
        model.setId(UUID.randomUUID());
        model.setDescription("desc");
        model.setType(TransactionType.CREDIT);
        model.setAmount(100.0);
        model.setSentAt(Instant.now());

        event = TransactionEvent.from(model, TransactionEvent.EventType.CREATED);

        entity = new TransactionEventEntity();
        entity.setId(UUID.randomUUID());
        entity.setTxId(model.getId());
        entity.setStatus(TransactionEvent.EventStatus.PENDING);
        entity.setCreatedAt(Instant.now());
    }

    // CREATE / UPDATE / DELETE EVENTS

    @Test
    void shouldCreateAndNotifyEvent_whenTransactionCreated() {
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(any())).thenReturn(entity);
        when(mapper.toModel(any())).thenReturn(event);
        when(notifier.notify(any())).thenReturn(true);

        service.transactionCreated(model);

        verify(repository, atLeastOnce()).save(any());
        verify(notifier).notify(any());
    }

    @Test
    void shouldCreateAndNotifyEvent_whenTransactionUpdated() {
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(any())).thenReturn(entity);
        when(mapper.toModel(any())).thenReturn(event);
        when(notifier.notify(any())).thenReturn(true);

        service.transactionUpdated(model);

        verify(repository, atLeastOnce()).save(any());
        verify(notifier).notify(any());
    }

    @Test
    void shouldCreateAndNotifyEvent_whenTransactionDeleted() {
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(any())).thenReturn(entity);
        when(mapper.toModel(any())).thenReturn(event);
        when(notifier.notify(any())).thenReturn(true);

        service.transactionDeleted(model.getId());

        verify(repository, atLeastOnce()).save(any());
        verify(notifier).notify(any());
    }

    // NOTIFY EVENT

    @Test
    void shouldMarkEventAsSent_whenNotificationSucceeds() {
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(any())).thenReturn(entity);
        when(mapper.toModel(any())).thenReturn(event);
        when(notifier.notify(any())).thenReturn(true);

        service.notifyEvent(event);

        verify(repository, atLeastOnce()).save(any());
        assertEquals(TransactionEvent.EventStatus.SENT, event.getStatus());
    }

    @Test
    void shouldNotUpdateStatus_whenNotificationFails() {
        when(notifier.notify(any())).thenReturn(false);

        service.notifyEvent(event);

        verify(repository, never()).save(any());
    }

    // PROCESS PENDING EVENTS

    @Test
    void shouldDoNothing_whenNoPendingEvents() {
        Page<TransactionEventEntity> emptyPage = Page.empty();

        when(repository.findByStatus(eq(TransactionEvent.EventStatus.PENDING), any()))
            .thenReturn(emptyPage);

        service.processPendingEvents();

        verify(repository).findByStatus(eq(TransactionEvent.EventStatus.PENDING), any());
        verify(repository, never()).save(any());
    }

    @Test
    void shouldProcessPendingEvents_whenEventsExist() {
        Page<TransactionEventEntity> page =
            new PageImpl<>(List.of(entity));

        when(repository.findByStatus(eq(TransactionEvent.EventStatus.PENDING), any()))
            .thenReturn(page);

        when(mapper.toModel(entity)).thenReturn(event);
        when(notifier.notify(any())).thenReturn(true);

        service.processPendingEvents();

        verify(repository).save(entity);
        assertEquals(TransactionEvent.EventStatus.SENT, entity.getStatus());
    }

    // PROCESS SINGLE EVENT

    @Test
    void shouldMarkAsSent_whenNotifySucceeds() {
        when(mapper.toModel(entity)).thenReturn(event);
        when(notifier.notify(any())).thenReturn(true);

        service.processEvent(entity);

        assertEquals(TransactionEvent.EventStatus.SENT, entity.getStatus());
        verify(repository).save(entity);
    }

    @Test
    void shouldMarkAsFailed_whenTimeoutExceeded() {
        entity.setCreatedAt(Instant.now().minusSeconds(1000));

        when(mapper.toModel(entity)).thenReturn(event);
        when(notifier.notify(any())).thenReturn(false);

        service.processEvent(entity);

        assertEquals(TransactionEvent.EventStatus.FAILED, entity.getStatus());
        verify(repository).save(entity);
    }

    @Test
    void shouldHandleException_andMarkAsFailed() {
        when(mapper.toModel(entity)).thenThrow(new RuntimeException("boom"));

        service.processEvent(entity);

        assertEquals(TransactionEvent.EventStatus.FAILED, entity.getStatus());
        verify(repository).save(entity);
    }
}
