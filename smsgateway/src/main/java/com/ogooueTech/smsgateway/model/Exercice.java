package com.ogooueTech.smsgateway.model;

import com.ogooueTech.smsgateway.enums.ExerciceStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "exercices", uniqueConstraints = @UniqueConstraint(name="uk_exercice_year", columnNames = "year"))
public class Exercice {

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false, length = 36)
    private UUID id;

    @Column(name="year", nullable=false)
    private Integer year;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=8)
    private ExerciceStatus status = ExerciceStatus.OPEN;

    private LocalDateTime createdAt;

    @PrePersist void pre() { createdAt = LocalDateTime.now(); }

    public UUID getId() { return id; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public ExerciceStatus getStatus() { return status; }
    public void setStatus(ExerciceStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
