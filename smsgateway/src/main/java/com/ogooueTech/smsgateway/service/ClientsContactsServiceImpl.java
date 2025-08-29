package com.ogooueTech.smsgateway.service;

import org.apache.poi.ss.usermodel.*;
import com.ogooueTech.smsgateway.exception.BadRequestException;
import com.ogooueTech.smsgateway.exception.NotFoundException;
import com.ogooueTech.smsgateway.model.ClientsContacts;
import com.ogooueTech.smsgateway.model.ClientsGroups;
import com.ogooueTech.smsgateway.repository.ClientsContactsRepository;
import com.ogooueTech.smsgateway.repository.ClientsGroupsRepository;
import io.jsonwebtoken.io.IOException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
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

    @Override
    public ClientsContacts addToGroup(String groupId, String number, String name) {
        ClientsGroups group = findGroupOr404(groupId);
        String normalized = normalizeNumber(number);
        validateNumber(normalized);

        String clientId = group.getClient().getIdclients();
        if (contactRepo.existsByClientIdAndContactNumberIgnoreCase(clientId, normalized)) {
            throw new BadRequestException("Ce numéro existe déjà pour ce client");
        }

        ClientsContacts c = new ClientsContacts();
        c.setClientsGroup(group);
        c.setClientId(clientId); // 🔴 explicite (et doublé par @PrePersist)
        c.setContactNumber(normalized);
        c.setContactName(normalizeName(name));
        return contactRepo.save(c);
    }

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

    @Override
    public ClientsContacts patch(String contactId, String number, String name) {
        ClientsContacts c = get(contactId);

        if (number != null) {
            String normalized = normalizeNumber(number);
            if (normalized.isBlank()) throw new BadRequestException("Le numéro ne peut pas être vide");
            validateNumber(normalized);

            if (!normalized.equalsIgnoreCase(c.getContactNumber())) {
                if (contactRepo.existsByClientIdAndContactNumberIgnoreCase(c.getClientId(), normalized)) {
                    throw new BadRequestException("Ce numéro existe déjà pour ce client");
                }
                c.setContactNumber(normalized);
            }
        }
        if (name != null) c.setContactName(normalizeName(name));

        return contactRepo.save(c);
    }

    @Override
    public void delete(String contactId) {
        if (!contactRepo.existsById(contactId)) {
            throw new NotFoundException("Contact introuvable: " + contactId);
        }
        contactRepo.deleteById(contactId);
    }

    @Override
    public ClientsContacts move(String contactId, String targetGroupId) {
        ClientsContacts c = get(contactId);
        ClientsGroups target = findGroupOr404(targetGroupId);

        String sourceClientId = c.getClientId();
        String targetClientId = target.getClient().getIdclients();
        if (!sourceClientId.equals(targetClientId)) {
            throw new BadRequestException("Déplacement interdit : les groupes appartiennent à des clients différents");
        }

        // Pas de doublon créé car on garde le même contact; on resynchronise le clientId
        c.setClientsGroup(target);
        c.setClientId(targetClientId); // 🔴 cohérence immédiate (et @PreUpdate le ferait aussi)
        return contactRepo.save(c);
    }

    @Override
    public ImportReportxls importCsvToGroup(String groupId, InputStream csvStream, Charset charset) {
        ClientsGroups group = findGroupOr404(groupId);
        String clientId = group.getClient().getIdclients();

        int total = 0, inserted = 0, duplicates = 0;
        List<String> duplicateNumbers = new java.util.ArrayList<>();

        try (var reader = new java.io.BufferedReader(new java.io.InputStreamReader(csvStream, charset))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                total++;
                if (first && line.toLowerCase().contains("number")) { first = false; continue; }
                first = false;

                String[] parts = line.split(",", -1);
                if (parts.length == 0) continue;
                String rawNumber = parts[0];
                String rawName = parts.length > 1 ? parts[1] : null;

                String normalized = normalizeNumber(rawNumber);
                if (normalized.isBlank()) continue;
                try {
                    validateNumber(normalized);
                } catch (BadRequestException e) {
                    duplicates++; duplicateNumbers.add(normalized + " (format invalide)");
                    continue;
                }

                if (contactRepo.existsByClientIdAndContactNumberIgnoreCase(clientId, normalized)) {
                    duplicates++; duplicateNumbers.add(normalized);
                    continue;
                }

                ClientsContacts c = new ClientsContacts();
                c.setClientsGroup(group);
                c.setClientId(clientId); // 🔴 explicite
                c.setContactNumber(normalized);
                c.setContactName(normalizeName(rawName));
                contactRepo.save(c);
                inserted++;
            }
        } catch (java.io.IOException io) {
            throw new BadRequestException("Impossible de lire le fichier CSV: " + io.getMessage());
        }

        return new ImportReportxls(groupId, total, inserted, duplicates, duplicateNumbers);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientsContacts> listAll() {
        return contactRepo.findAll();
    }


    /* Helpers */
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
        return number.trim().replaceAll("[\\s\\-\\.()]", "");
    }

    private void validateNumber(String number) {
        if (!number.matches("^\\+?\\d{8,15}$")) {
            throw new BadRequestException("Format de numéro invalide (ex: +241066000000)");
        }
    }

    private String normalizeName(String name) {
        if (name == null) return null;
        String t = name.trim();
        return t.isEmpty() ? null : t;
    }


    @Override
    public ImportReport importXlsxToGroup(String groupId, InputStream xlsxStream) throws IOException, java.io.IOException {
        ClientsGroups group = findGroupOr404(groupId);
        String clientId = group.getClient().getIdclients();

        int total = 0, inserted = 0, duplicates = 0;
        List<String> duplicateNumbers = new java.util.ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(xlsxStream)) {
            DataFormatter formatter = new DataFormatter(java.util.Locale.ROOT);
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            Sheet sheet = workbook.getSheetAt(0);

            for (Row row : sheet) {
                if (row == null) continue;

                // sauter l’entête si la 1ère cellule contient "number"
                if (row.getRowNum() == 0) {
                    String h0 = cellToString(row, 0, formatter, evaluator).toLowerCase();
                    if (h0.contains("number") || h0.contains("numéro") || h0.contains("telephone")) {
                        continue;
                    }
                }

                total++;

                String rawNumber = cellToString(row, 0, formatter, evaluator);
                String rawName   = cellToString(row, 1, formatter, evaluator);

                String normalized = normalizeNumber(rawNumber);
                if (normalized.isBlank()) continue;

                try {
                    validateNumber(normalized);
                } catch (BadRequestException e) {
                    duplicates++; duplicateNumbers.add(normalized + " (format invalide)");
                    continue;
                }

                if (contactRepo.existsByClientIdAndContactNumberIgnoreCase(clientId, normalized)) {
                    duplicates++; duplicateNumbers.add(normalized);
                    continue;
                }

                ClientsContacts c = new ClientsContacts();
                c.setClientsGroup(group);
                c.setClientId(clientId);
                c.setContactNumber(normalized);
                c.setContactName(normalizeName(rawName));
                contactRepo.save(c);
                inserted++;
            }
        }

        return new ImportReport(groupId, total, inserted, duplicates, duplicateNumbers);
    }

    /** Convertit n’importe quelle cellule en String sans lever d’exception (NUMERIC, STRING, FORMULA, etc.) */
    private String cellToString(Row row, int cellIndex, DataFormatter formatter, FormulaEvaluator evaluator) {
        if (row == null) return "";
        Cell cell = row.getCell(cellIndex);
        if (cell == null) return "";
        // formatte comme affiché dans Excel: évite "Cannot get a STRING value from a NUMERIC cell"
        String v = formatter.formatCellValue(cell, evaluator);
        return v != null ? v.trim() : "";
    }



}
