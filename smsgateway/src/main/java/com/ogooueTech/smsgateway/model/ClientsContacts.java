package com.ogooueTech.smsgateway.model;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(
        name = "client_contacts")
public class ClientsContacts {
    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id_clients_contacts", nullable = false, length = 36, updatable = false)
    private String idClientsContacts;

    @Column(name = "contact_number", nullable = false, length = 32)
    private String contactNumber;

    @Column(name = "contact_name", length = 120)
    private String contactName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "group_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_client_contacts_group")
    )
    private ClientsGroups clientsGroup;

    // -------------------- Getters / Setters --------------------

    public String getIdClientsContacts() {
        return idClientsContacts;
    }

    public void setIdClientsContacts(String idClientsContacts) {
        this.idClientsContacts = idClientsContacts;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public ClientsGroups getClientsGroup() {
        return clientsGroup;
    }

    public void setClientsGroup(ClientsGroups clientsGroup) {
        this.clientsGroup = clientsGroup;
    }
}
