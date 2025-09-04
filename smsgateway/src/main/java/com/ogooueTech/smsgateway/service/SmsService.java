package com.ogooueTech.smsgateway.service;

import com.ogooueTech.smsgateway.enums.SmsStatus;
import com.ogooueTech.smsgateway.enums.SmsType;
import com.ogooueTech.smsgateway.model.Client;
import com.ogooueTech.smsgateway.model.SmsMessage;
import com.ogooueTech.smsgateway.model.SmsRecipient;
import com.ogooueTech.smsgateway.repository.ClientRepository;
import com.ogooueTech.smsgateway.repository.SmsMessageRepository;
import com.ogooueTech.smsgateway.repository.SmsRecipientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class SmsService {

    private final SmsMessageRepository smsRepo;
    private final SmsRecipientRepository recRepo;
    private final ClientRepository clientRepo; // injection par constructeur uniquement

    public SmsService(SmsMessageRepository smsRepo, SmsRecipientRepository recRepo, ClientRepository clientRepo) {
        this.smsRepo = smsRepo;
        this.recRepo = recRepo;
        this.clientRepo = clientRepo;
    }

    /** Valide la clé API et sa correspondance avec le clientId, renvoie l'entité Client si OK. */
    public Client assertApiKey(String apiKey, String clientId) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("Clé API requise");
        }
        Client client = clientRepo.findByCleApi(apiKey)
                .orElseThrow(() -> new IllegalArgumentException("Clé API invalide"));

        if (clientId != null && !client.getIdclients().equals(clientId)) {
            throw new IllegalArgumentException("Clé API non associée à ce client");
        }
        return client;
    }

    // Générateur ref 6 chiffres
    private static final java.util.concurrent.atomic.AtomicLong LAST_REF =
            new java.util.concurrent.atomic.AtomicLong(900000);
    private String generateRef() { return String.format("%06d", LAST_REF.incrementAndGet()); }

    /* ---------- Création ---------- */

    // UNIDES
    public SmsMessage createUnides(String clientId, String emetteur, String destinataire, String corps) {
        validatePhone(destinataire);
        validateBody(corps);
        SmsMessage sms = new SmsMessage();
        sms.setRef(generateRef());
        sms.setType(SmsType.UNIDES);
        sms.setClientId(clientId);
        sms.setEmetteur(emetteur);
        sms.setDestinataire(normalizePhone(destinataire));
        sms.setCorps(corps);
        sms.setStatut(SmsStatus.EN_ATTENTE);
        sms.setNbDejaEnvoye(0);
        return smsRepo.save(sms);
    }

    // MULDES
    public SmsMessage createMuldes(String clientId, String emetteur, List<String> numeros, String corps) {
        validateBody(corps);
        if (numeros == null || numeros.isEmpty()) throw new IllegalArgumentException("Aucun destinataire");

        SmsMessage sms = baseMulti(clientId, emetteur, corps, SmsType.MULDES);

        // ✅ parent d'abord (insert + flush), puis enfants
        SmsMessage saved = smsRepo.saveAndFlush(sms);
        persistRecipients(saved, numeros);
        return saved;
    }

    // MULDESP
    public SmsMessage createMuldesp(String clientId, String emetteur, List<String> numeros, String corps,
                                    LocalDateTime dateDebut, Integer nbParJour,
                                    Integer intervalleMinutes, LocalDateTime dateFin) {
        validateBody(corps);
        if (dateDebut == null || nbParJour == null || intervalleMinutes == null || dateFin == null)
            throw new IllegalArgumentException("Paramètres de planification manquants");
        if (dateDebut.isAfter(dateFin)) throw new IllegalArgumentException("dateDebut > dateFin");

        SmsMessage sms = baseMulti(clientId, emetteur, corps, SmsType.MULDESP);
        sms.setDateDebutEnvoi(dateDebut);
        sms.setProchaineHeureEnvoi(dateDebut);
        sms.setNbParJour(nbParJour);
        sms.setIntervalleMinutes(intervalleMinutes);
        sms.setDateFinEnvoi(dateFin);

        // ✅ parent d'abord (insert + flush), puis enfants
        SmsMessage saved = smsRepo.saveAndFlush(sms);
        persistRecipients(saved, numeros);
        return saved;
    }

    private SmsMessage baseMulti(String clientId, String emetteur, String corps, SmsType type) {
        SmsMessage sms = new SmsMessage();
        sms.setRef(generateRef());
        sms.setType(type);
        sms.setClientId(clientId);
        sms.setEmetteur(emetteur);
        sms.setCorps(corps);
        sms.setStatut(SmsStatus.EN_ATTENTE);
        sms.setNbDejaEnvoye(0);
        return sms;
    }

    private void persistRecipients(SmsMessage sms, List<String> nums) {
        for (String n : nums) {
            String normalized = normalizePhone(n);
            validatePhone(normalized);
            SmsRecipient r = new SmsRecipient();
            r.setSms(sms);
            r.setNumero(normalized);
            r.setStatut(SmsStatus.EN_ATTENTE);
            recRepo.save(r);
        }
    }

    /* ---------- Envoi ---------- */

    public void envoyerImmediate(SmsMessage sms) {
        if (sms.getType() == SmsType.UNIDES) {
            envoyerUnitaire(sms.getDestinataire(), sms);
        } else if (sms.getType() == SmsType.MULDES) {
            var recs = recRepo.findAll().stream()
                    .filter(r -> r.getSms().getRef().equals(sms.getRef()) && r.getStatut() == SmsStatus.EN_ATTENTE)
                    .toList();
            for (var r : recs) envoyerUnitaire(r.getNumero(), sms, r);
        }
        sms.setStatut(SmsStatus.ENVOYE);
        smsRepo.save(sms);
    }

    public void tickPlanification() {
        var planifies = smsRepo.findByTypeAndStatut(SmsType.MULDESP, SmsStatus.EN_ATTENTE);
        var now = LocalDateTime.now();
        for (SmsMessage sms : planifies) {
            if (sms.getProchaineHeureEnvoi() == null || now.isBefore(sms.getProchaineHeureEnvoi())) continue;
            if (sms.getDateFinEnvoi() != null && now.isAfter(sms.getDateFinEnvoi())) {
                sms.setStatut(SmsStatus.ENVOYE);
                smsRepo.save(sms);
                continue;
            }
            int quota = Math.max(1, sms.getNbParJour() == null ? 1 : sms.getNbParJour());
            int interval = Math.max(1, sms.getIntervalleMinutes() == null ? 1 : sms.getIntervalleMinutes());

            var aEnvoyer = recRepo.findAll().stream()
                    .filter(r -> r.getSms().getRef().equals(sms.getRef()) && r.getStatut() == SmsStatus.EN_ATTENTE)
                    .limit(quota)
                    .toList();

            for (var r : aEnvoyer) envoyerUnitaire(r.getNumero(), sms, r);

            boolean reste = recRepo.findAll().stream()
                    .anyMatch(r -> r.getSms().getRef().equals(sms.getRef()) && r.getStatut() == SmsStatus.EN_ATTENTE);

            if (!reste) {
                sms.setStatut(SmsStatus.ENVOYE);
            } else {
                sms.setProchaineHeureEnvoi(now.plusMinutes(interval));
            }
            smsRepo.save(sms);
        }
    }

    /* ---------- Mock passerelle ---------- */
    private void envoyerUnitaire(String numero, SmsMessage sms) {
        int current = sms.getNbDejaEnvoye() == null ? 0 : sms.getNbDejaEnvoye();
        sms.setNbDejaEnvoye(current + 1);
    }

    private void envoyerUnitaire(String numero, SmsMessage sms, SmsRecipient r) {
        r.setStatut(SmsStatus.ENVOYE);
        recRepo.save(r);
        int current = sms.getNbDejaEnvoye() == null ? 0 : sms.getNbDejaEnvoye();
        sms.setNbDejaEnvoye(current + 1);
    }

    /* ---------- Helpers ---------- */
    private String normalizePhone(String number) {
        return number == null ? "" : number.trim().replaceAll("[\\s\\-\\.()]", "");
    }
    private void validatePhone(String number) {
        if (number == null || !number.matches("^\\+?\\d{8,15}$"))
            throw new IllegalArgumentException("Numéro invalide");
    }
    private void validateBody(String body) {
        if (body == null || body.isBlank() || body.length() > 160)
            throw new IllegalArgumentException("Corps de SMS invalide (1..160)");
    }
}
