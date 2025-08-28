package com.ogooueTech.smsgateway.model;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "clients_groups")
public class ClientsGroups {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id_clients_groups", nullable = false, length = 36, updatable = false)
    private String idClientsGroups;

    @Column(name = "group_name", nullable = false, length = 100)
    private String nomGroupe;

    @Column(name = "group_description", length = 255)
    private String descriptionGroupe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_contact_groupe_client"))
    private Client client;

    // --- Getters / Setters ---

    public String getIdClientsGroups() {
        return idClientsGroups;
    }

    public void setIdClientsGroups(String idContactGroup) {
        this.idClientsGroups = idContactGroup;
    }

    public String getNomGroupe() {
        return nomGroupe;
    }

    public void setNomGroupe(String nomGroupe) {
        this.nomGroupe = nomGroupe;
    }

    public String getDescriptionGroupe() {
        return descriptionGroupe;
    }

    public void setDescriptionGroupe(String descriptionGroupe) {
        this.descriptionGroupe = descriptionGroupe;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }
}
