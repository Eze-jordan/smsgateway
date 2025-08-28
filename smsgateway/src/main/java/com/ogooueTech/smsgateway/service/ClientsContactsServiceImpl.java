package com.ogooueTech.smsgateway.service;

import com.ogooueTech.smsgateway.exception.BadRequestException;
import com.ogooueTech.smsgateway.exception.NotFoundException;
import com.ogooueTech.smsgateway.model.ClientsContacts;
import com.ogooueTech.smsgateway.model.ClientsGroups;
import com.ogooueTech.smsgateway.repository.ClientsContactsRepository;
import com.ogooueTech.smsgateway.repository.ClientsGroupsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClientsContactsServiceImpl implements ClientsContactsService {

    private final ClientsContactsRepository contactRepo;
    private final ClientsGroupsRepository groupRepo;

    public ClientsContactsServiceImpl(ClientsContactsRepository contactRepo,
                                      ClientsGroupsRepository groupRepo) {
        this.contactRepo = contactRepo;
        this.groupRepo = groupRepo;
    }

    /* -------------------- Create -------------------- */

    @Override
    public ClientsContacts addToGroup(String groupId, String number, String name) {
        ClientsGroups group = findGroupOr404(groupId);

        String normalizedNumber = normalizeNumber(number);
        validateNumber(normalizedNumber);

        // Unicité du numéro dans le groupe
        if (contactRepo.existsByClientsGroup_IdClientsGroupsAndContactNumberIgnoreCase(groupId, normalizedNumber)) {
            throw new BadRequestException("Ce numéro existe déjà dans ce groupe");
        }

        ClientsContacts c = new ClientsContacts();
        c.setClientsGroup(group);
        c.setContactNumber(normalizedNumber);
        c.setContactName(normalizeName(name));

        return contactRepo.save(c);
    }

    /* -------------------- Read -------------------- */

    @Override
    @Transactional(readOnly = true)
    public List<ClientsContacts> listByGroup(String groupId) {
        assertGroupExists(groupId);
        return contactRepo.findAllByClientsGroup_IdClientsGroupsOrderByCreatedAtDesc(groupId);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientsContacts get(String contactId) {
        return contactRepo.findById(contactId)
                .orElseThrow(() -> new NotFoundException("Contact introuvable: " + contactId));
    }

    /* -------------------- Update -------------------- */

    @Override
    public ClientsContacts patch(String contactId, String number, String name) {
        ClientsContacts c = get(contactId);

        if (number != null) {
            String normalizedNumber = normalizeNumber(number);
            if (normalizedNumber.isBlank()) {
                throw new BadRequestException("Le numéro ne peut pas être vide");
            }
            validateNumber(normalizedNumber);

            // Vérifie l'unicité uniquement s'il y a un changement
            if (!normalizedNumber.equalsIgnoreCase(c.getContactNumber())
                    && contactRepo.existsByClientsGroup_IdClientsGroupsAndContactNumberIgnoreCase(
                    c.getClientsGroup().getIdClientsGroups(), normalizedNumber)) {
                throw new BadRequestException("Ce numéro existe déjà dans ce groupe");
            }
            c.setContactNumber(normalizedNumber);
        }

        if (name != null) {
            c.setContactName(normalizeName(name));
        }

        return contactRepo.save(c);
    }

    /* -------------------- Delete -------------------- */

    @Override
    public void delete(String contactId) {
        if (!contactRepo.existsById(contactId)) {
            throw new NotFoundException("Contact introuvable: " + contactId);
        }
        contactRepo.deleteById(contactId);
    }

    /* -------------------- Helpers -------------------- */

    private ClientsGroups findGroupOr404(String groupId) {
        return groupRepo.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Groupe introuvable: " + groupId));
    }

    private void assertGroupExists(String groupId) {
        if (!groupRepo.existsById(groupId)) {
            throw new NotFoundException("Groupe introuvable: " + groupId);
        }
    }

    private String normalizeNumber(String number) {
        if (number == null) return "";
        // supprime espaces et tirets, conserve le + initial
        String n = number.trim().replaceAll("[\\s-]", "");
        // Exemple : transformer 00xx en +xx si tu le souhaites
        // if (n.startsWith("00")) n = "+" + n.substring(2);
        return n;
    }

    private void validateNumber(String number) {
        // Validation simple : + optionnel, 8 à 15 chiffres
        if (!number.matches("^\\+?\\d{8,15}$")) {
            throw new BadRequestException("Format de numéro invalide (ex: +241066000000)");
        }
    }

    private String normalizeName(String name) {
        if (name == null) return null;
        String t = name.trim();
        return t.isEmpty() ? null : t;
    }
}
