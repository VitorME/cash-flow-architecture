package com.vitorme.consolidation.infrastructure.web.controller;

import static org.springframework.http.HttpStatus.OK;

import java.time.LocalDate;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vitorme.consolidation.core.model.Consolidation;
import com.vitorme.consolidation.core.service.ConsolidationService;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/consolidations")
@AllArgsConstructor
public class ConsolidationController {

    private final ConsolidationService service;

    @PreAuthorize("hasRole('DCB_VIEWER')")
    @GetMapping
    @ResponseStatus(OK)
    public Consolidation getToday() {
        var date = LocalDate.now();
        log.debug("Get - Today: {}", date);
        Consolidation dto = service.get(date);
        log.debug("Get - Response: {}", dto);
        return dto;
    }

    @PreAuthorize("hasRole('DCB_VIEWER')")
    @GetMapping("/{date}")
    @ResponseStatus(OK)
    public Consolidation get(@PathVariable LocalDate date) {
        log.debug("Get - Date: {}", date);
        Consolidation dto = service.get(date);
        log.debug("Get - Response: {}", dto);
        return dto;
    }

}
