package com.ogooueTech.smsgateway.model;

import com.ogooueTech.smsgateway.enums.InvoiceStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name="invoices",
        uniqueConstraints = @UniqueConstraint(name = "uk_invoice_client_month",
                columnNames = {"client_id","exercice_year","month"}))
public class Invoice {

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable=false, updatable=false, length=36)
    private UUID id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="client_id", nullable=false)
    private Client client;

    @Column(name="exercice_year", nullable=false)
    private Integer exerciceYear;

    @Column(nullable=false) // 1..12
    private Integer month;

    @Column(nullable=false)
    private Integer smsCount;           // consommation du mois (soldeNet)

    @Column(nullable=false, precision=12, scale=4)
    private BigDecimal unitPrice;       // prix/SMS au moment de la facture

    @Column(nullable=false, precision=14, scale=4)
    private BigDecimal amount;          // smsCount * unitPrice

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=10)
    private InvoiceStatus status = InvoiceStatus.DRAFT;

    private LocalDateTime generatedAt;
    private LocalDateTime issuedAt;
    private LocalDateTime paidAt;

    @PrePersist void pre() { generatedAt = LocalDateTime.now(); }

    public UUID getId() { return id; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Integer getExerciceYear() { return exerciceYear; }
    public void setExerciceYear(Integer exerciceYear) { this.exerciceYear = exerciceYear; }
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }
    public Integer getSmsCount() { return smsCount; }
    public void setSmsCount(Integer smsCount) { this.smsCount = smsCount; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public InvoiceStatus getStatus() { return status; }
    public void setStatus(InvoiceStatus status) { this.status = status; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}
