package com.ogooueTech.smsgateway.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name="billing_calendar",
        uniqueConstraints = @UniqueConstraint(name="uk_cal_exo_month", columnNames = {"exercice_id","month"}))
public class BillingCalendar {

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable=false, updatable=false, length=36)
    private UUID id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="exercice_id", nullable=false)
    private Exercice exercice;

    @Column(nullable=false) // 1..12
    private Integer month;

    @Column(nullable=false)
    private LocalDate startDate;

    @Column(nullable=false)
    private LocalDate endDate;

    @Column(nullable=false)
    private LocalDate invoiceDate;

    public UUID getId() { return id; }
    public Exercice getExercice() { return exercice; }
    public void setExercice(Exercice exercice) { this.exercice = exercice; }
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public LocalDate getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(LocalDate invoiceDate) { this.invoiceDate = invoiceDate; }

    public void setId(UUID id) {
        this.id = id;
    }
}
