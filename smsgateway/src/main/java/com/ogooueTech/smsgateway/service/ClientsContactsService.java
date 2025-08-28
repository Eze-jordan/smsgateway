package com.ogooueTech.smsgateway.service;

import com.ogooueTech.smsgateway.model.ClientsContacts;
import com.ogooueTech.smsgateway.model.ClientsGroups;
import com.ogooueTech.smsgateway.repository.ClientsContactsRepository;
import com.ogooueTech.smsgateway.repository.ClientsGroupsRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ClientsContactsService {

    private final ClientsContactsRepository contactRepo;
    private final ClientsGroupsRepository groupRepo;

    public ClientsContacts addToGroup(String groupId, String number, String name) {
        ClientsGroups group = groupRepo.findById(groupId)
                .orElseThrow(() -> new EntityNotFoundException("Groupe introuvable: " + groupId));

        if (contactRepo.existsByClientsGroup_IdContactGroupAndContactNumber(groupId, number)) {
            throw new IllegalArgumentException("Ce numéro existe déjà dans ce groupe");
        }

        var c = new ClientsContacts();
        c.setClientsGroup(group);
        c.setContactNumber(number);
        c.setContactName(name);
        return contactRepo.save(c);
    }

    public List<ClientsContacts> listByGroup(String groupId) {
        // (Validation que le groupe existe — utile pour 404)
        if (!groupRepo.existsById(groupId)) {
            throw new EntityNotFoundException("Groupe introuvable: " + groupId);
        }
        return contactRepo.findAllByClientsGroup_IdContactGroup(groupId);
    }

    public ClientsContacts get(String contactId) {
        return contactRepo.findById(contactId)
                .orElseThrow(() -> new EntityNotFoundException("Contact introuvable: " + contactId));
    }

    public ClientsContacts patch(String contactId, String number, String name) {
        var c = get(contactId);

        if (number != null && !number.isBlank()) {
            // si on change le numéro, s'assurer de l'unicité dans le groupe
            if (!number.equals(c.getContactNumber()) &&
                    contactRepo.existsByClientsGroup_IdContactGroupAndContactNumber(
                            c.getClientsGroup().getIdClientsGroups(), number)) {
                throw new IllegalArgumentException("Ce numéro existe déjà dans ce groupe");
            }
            c.setContactNumber(number);
        }
        if (name != null) c.setContactName(name);

        return contactRepo.save(c);
    }

    public void delete(String contactId) {
        if (!contactRepo.existsById(contactId)) {
            throw new EntityNotFoundException("Contact introuvable: " + contactId);
        }
        contactRepo.deleteById(contactId);
    }
}
