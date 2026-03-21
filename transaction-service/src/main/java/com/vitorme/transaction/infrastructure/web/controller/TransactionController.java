package com.vitorme.transaction.infrastructure.web.controller;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.NO_CONTENT;
import static org.springframework.http.HttpStatus.OK;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vitorme.transaction.core.model.Transaction;
import com.vitorme.transaction.core.service.TransactionService;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/transactions")
@AllArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PreAuthorize("hasRole('TXN_VIEWER')")
    @GetMapping
    @ResponseStatus(OK)
    public List<Transaction> find(
            @RequestParam(defaultValue = "0", required = false) Integer page,
            @RequestParam(defaultValue = "10", required = false) Integer size
    ) {
        log.debug("Find - Page: {}, Size: {}", page, size);
        List<Transaction> response = service.find(page, size);
        log.debug("Find - Response: {}", response);
        return response;
    }

    @PreAuthorize("hasRole('TXN_VIEWER')")
    @GetMapping("/{id}")
    @ResponseStatus(OK)
    public Transaction get(@PathVariable UUID id) {
        log.debug("Get - ID: {}", id);
        Transaction dto = service.get(id);
        log.debug("Get - Response: {}", dto);
        return dto;
    }

    @PreAuthorize("hasRole('TXN_EDITOR')")
    @PostMapping
    @ResponseStatus(CREATED)
    public Transaction create(@RequestBody Transaction dto) throws Exception {
        log.debug("Create - Body: {}", dto);
        Transaction savedDto = service.create(dto);
        log.debug("Create - Response: {}", savedDto);
        return savedDto;
    }

    @PreAuthorize("hasRole('TXN_EDITOR')")
    @PutMapping("/{id}")
    @ResponseStatus(OK)
    public Transaction update(@RequestBody Transaction dto, @PathVariable UUID id) throws Exception {
        log.debug("Update - Body: {}", dto);
        dto.setId(id);
        Transaction savedDto = service.update(dto);
        log.debug("Update - Response: {}", savedDto);
        return savedDto;
    }

    @PreAuthorize("hasRole('TXN_EDITOR')")
    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        log.debug("Delete - ID: {}", id);
        service.delete(id);
        log.debug("Delete - ID: {} done", id);
    }

}
