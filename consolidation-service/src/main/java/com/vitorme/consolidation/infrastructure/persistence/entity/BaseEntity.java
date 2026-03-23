package com.vitorme.consolidation.infrastructure.persistence.entity;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.mapstruct.Mapping;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @JsonInclude(Include.NON_NULL)
    protected UUID id;

    @UpdateTimestamp
    protected Instant updatedAt;

    @CreationTimestamp
    @Column(updatable = false)
    protected Instant createdAt;

    protected Boolean deleted = false;

    @Retention(RetentionPolicy.CLASS)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    public static @interface MappingToEntity {}

}
