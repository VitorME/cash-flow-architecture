package com.vitorme.consolidation.core.model;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Consolidation {

    @JsonIgnore
    private UUID id;
    private LocalDate date;
    private Boolean closed;
    private Double finalBalance;
    private Double previousBalance;
    private List<Transaction> transactions;

}
