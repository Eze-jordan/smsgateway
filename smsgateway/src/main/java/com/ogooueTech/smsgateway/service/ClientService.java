package com.ogooueTech.smsgateway.service;

import com.ogooueTech.smsgateway.dtos.ClientDTO;
import com.ogooueTech.smsgateway.enums.Role;
import com.ogooueTech.smsgateway.enums.StatutCompte;
import com.ogooueTech.smsgateway.mapper.ClientMapper;
import com.ogooueTech.smsgateway.model.Client;
import com.ogooueTech.smsgateway.model.Manager;
import com.ogooueTech.smsgateway.repository.ClientRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;

@Service
@Transactional

public class ClientService {

    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    public ClientService(ClientRepository clientRepository, PasswordEncoder passwordEncoder, NotificationService notificationService) {
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
    }


    // Compteur ID client (6 chiffres) — initialisé sur le max existant
    private static final java.util.concurrent.atomic.AtomicLong LAST_CLIENT_ID =
            new java.util.concurrent.atomic.AtomicLong(700000);

    @jakarta.annotation.PostConstruct
    public void initClientLastId() {
        long max = 700000L;
        for (var c : clientRepository.findAll()) {
            try {
                if (c.getIdclients() != null && c.getIdclients().matches("\\d{6}")) {
                    long v = Long.parseLong(c.getIdclients());
                    if (v > max) max = v;
                }
            } catch (NumberFormatException ignored) {}
        }
        LAST_CLIENT_ID.set(max);
    }

    private String generateClientId() {
        String id;
        do {
            long next = LAST_CLIENT_ID.incrementAndGet();
            id = String.format("%06d", next);
        } while (clientRepository.existsById(id));
        return id;
    }
    /* ---------- Génération clé API sûre & unique ---------- */

    // Clé API hex aléatoire (48 hexdigits)
    private String generateApiKey() {
        var sr = new java.security.SecureRandom();
        byte[] bytes = new byte[24]; // 192 bits
        String apiKey;
        do {
            sr.nextBytes(bytes);
            apiKey = java.util.HexFormat.of().formatHex(bytes);
        } while (clientRepository.existsByCleApi(apiKey));
        return apiKey;
    }

    // Mot de passe temporaire robuste (12+ chars)
    private String generateTempPassword() {
        // 4 catégories : upper / lower / digit / special, puis mix aléatoire
        String U = "ABCDEFGHJKLMNPQRSTUVWXYZ";
        String L = "abcdefghijkmnopqrstuvwxyz";
        String D = "23456789";
        String S = "@#$%&*?!";
        java.security.SecureRandom r = new java.security.SecureRandom();

        StringBuilder sb = new StringBuilder();
        sb.append(U.charAt(r.nextInt(U.length())));
        sb.append(L.charAt(r.nextInt(L.length())));
        sb.append(D.charAt(r.nextInt(D.length())));
        sb.append(S.charAt(r.nextInt(S.length())));

        String ALL = U + L + D + S;
        int targetLen = 14; // longueur finale
        while (sb.length() < targetLen) {
            sb.append(ALL.charAt(r.nextInt(ALL.length())));
        }

        // shuffle
        char[] arr = sb.toString().toCharArray();
        for (int i = arr.length - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            char tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
        }
        return new String(arr);
    }

    /** Création d’un client par un Manager */
    public ClientDTO createByManager(ClientDTO dto) {
        if (dto == null) throw new IllegalArgumentException("Payload manquant");
        if (dto.getEmail() == null || dto.getEmail().isBlank())
            throw new IllegalArgumentException("Email client obligatoire");
        if (clientRepository.existsByEmail(dto.getEmail()))
            throw new IllegalArgumentException("Un client avec cet email existe déjà");

        // Mapping DTO -> Entity (le DTO peut ne pas contenir de motDePasse)
        Client entity = ClientMapper.toEntity(dto);

        // ⚠️ Générer l’ID AVANT le save (évite la contrainte NOT NULL)
        if (entity.getIdclients() == null || entity.getIdclients().isBlank()) {
            entity.setIdclients(generateClientId());
        }

        // Valeurs côté serveur
        if (entity.getRole() == null) entity.setRole(Role.CLIENT_USER);
        if (entity.getSoldeNet() == null) entity.setSoldeNet(0);
        if (entity.getStatutCompte() == null) entity.setStatutCompte(StatutCompte.ACTIF);

        // Génère la clé API
        String apiKey = generateApiKey();
        entity.setCleApi(apiKey);

        // Génère le mot de passe temporaire + hash
        String rawPassword = generateTempPassword();
        entity.setMotDePasse(passwordEncoder.encode(rawPassword));

        // Persist
        Client saved = clientRepository.save(entity);

        // Envoi email d’accès (ID + email + MDP clair + clé API)
        notificationService.envoyerAccesClient(saved, rawPassword);

        // Retour DTO
        return ClientMapper.toDto(saved);
    }


    public List<ClientDTO> findAll() {
        return clientRepository.findAll().stream().map(ClientMapper::toDto).toList();
    }

    public ClientDTO findById(String id) {
        Client e = clientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Client introuvable: " + id));
        return ClientMapper.toDto(e);
    }

    /** Mise à jour partielle par un manager (hors champs contrôlés serveur) */
    public ClientDTO patch(String id, ClientDTO dto) {
        Client e = clientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Client introuvable: " + id));

        // Unicité email si modification
        if (dto.getEmail() != null && !dto.getEmail().equalsIgnoreCase(e.getEmail())
                && clientRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Un client avec cet email existe déjà");
        }

        // Applique les champs non nuls
        ClientMapper.updateEntityFromDto(dto, e);

        // Hash si mot de passe fourni
        if (dto.getMotDePasse() != null && !dto.getMotDePasse().isBlank()) {
            e.setMotDePasse(passwordEncoder.encode(dto.getMotDePasse()));
        }

        // Protège les champs côté serveur (ne pas écraser)
        // cleApi, statutCompte, soldeNet sont gérés côté back
        return ClientMapper.toDto(clientRepository.save(e));
    }

    public void delete(String id) {
        if (!clientRepository.existsById(id))
            throw new EntityNotFoundException("Client introuvable: " + id);
        clientRepository.deleteById(id);
    }

}
