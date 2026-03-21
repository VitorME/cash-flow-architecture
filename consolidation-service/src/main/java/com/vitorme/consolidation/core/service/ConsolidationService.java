package com.vitorme.consolidation.core.service;

import java.time.LocalDate;

import com.vitorme.consolidation.core.model.Consolidation;
import com.vitorme.consolidation.core.model.TransactionSnapshot;

public interface ConsolidationService {

    public Consolidation get(LocalDate date);
    public void closeLastDay();
    public void updateTransaction(TransactionSnapshot snapshot);

}
