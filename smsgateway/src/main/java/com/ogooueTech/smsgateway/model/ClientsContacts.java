package com.ogooueTech.smsgateway.model;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;

@Entity
@Table(
        name = "client_contacts",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_contacts_group_number",
                columnNames = {"group_id", "contact_number"}
        )
)
public class ClientsContacts {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id_clients_contacts", nullable = false, length = 36, updatable = false)
    private String idClientsContacts;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false) // FK NOT NULL en base
    private ClientsGroups clientsGroup;

    @Column(name = "contact_number", nullable = false, length = 32)
    private String contactNumber;

    @Column(name = "contact_name", length = 120)
    private String contactName;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        this.createdAt = (this.createdAt == null) ? Instant.now() : this.createdAt;
        this.updatedAt = this.createdAt;
    }
    @PreUpdate
    void preUpdate() { this.updatedAt = Instant.now(); }

    // Getters / Setters...
    public String getIdClientsContacts() { return idClientsContacts; }
    public void setIdClientsContacts(String id) { this.idClientsContacts = id; }

    public ClientsGroups getClientsGroup() { return clientsGroup; }
    public void setClientsGroup(ClientsGroups g) { this.clientsGroup = g; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String n) { this.contactNumber = n; }

    public String getContactName() { return contactName; }
    public void setContactName(String n) { this.contactName = n; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
