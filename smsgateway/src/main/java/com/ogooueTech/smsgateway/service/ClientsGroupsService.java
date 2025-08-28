package com.ogooueTech.smsgateway.service;

import com.ogooueTech.smsgateway.model.ClientsGroups;
import com.ogooueTech.smsgateway.repository.ClientRepository;
import com.ogooueTech.smsgateway.repository.ClientsGroupsRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ClientsGroupsService {

    private final ClientsGroupsRepository groupRepo;
    private final ClientRepository clientRepo;

    public ClientsGroups create(String clientId, String nom, String description) {
        var client = clientRepo.findById(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Client introuvable: " + clientId));

        if (groupRepo.existsByNomGroupeAndClient_Idclients(nom, clientId)) {
            throw new IllegalArgumentException("Un groupe avec ce nom existe déjà pour ce client");
        }

        var g = new ClientsGroups();
        g.setClient(client);
        g.setNomGroupe(nom);
        g.setDescriptionGroupe(description);
        return groupRepo.save(g);
    }

    public List<ClientsGroups> listByClient(String clientId) {
        return groupRepo.findAllByClient_Idclients(clientId);
    }

    public ClientsGroups get(String groupId) {
        return groupRepo.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Groupe introuvable: " + groupId));
    }

    public ClientsGroups patch(String groupId, String nom, String description) {
        var g = get(groupId);
        if (nom != null && !nom.isBlank()) {
            // si on change de nom, vérifie l'unicité pour le même client
            if (!nom.equals(g.getNomGroupe()) &&
                    groupRepo.existsByNomGroupeAndClient_Idclients(nom, g.getClient().getIdclients())) {
                throw new IllegalArgumentException("Nom de groupe déjà utilisé pour ce client");
            }
            g.setNomGroupe(nom);
        }
        if (description != null) g.setDescriptionGroupe(description);
        return groupRepo.save(g);
    }

    public void delete(String groupId) {
        if (!groupRepo.existsById(groupId)) {
            throw new EntityNotFoundException("Groupe introuvable: " + groupId);
        }
        groupRepo.deleteById(groupId);
    }
}
