package com.vitorme.consolidation.infrastructure.web.controller;

import static org.springframework.http.HttpStatus.OK;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vitorme.consolidation.core.model.TransactionEvent;
import com.vitorme.consolidation.core.service.ConsolidationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/webhooks/transactions")
@RequiredArgsConstructor
public class TransactionWebhookController {

    private final ConsolidationService service;

    @PreAuthorize("hasRole('TXN_EDITOR')")
    @PostMapping
    @ResponseStatus(OK)
    public String notifyTransaction(@RequestBody TransactionEvent dto) throws Exception {
        log.debug("TransactionEvent - Body: {}", dto);
        service.updateTransaction(dto);
        var response = "ok";
        log.debug("TransactionEvent - Response: {}", response);
        return response;
    }

}
