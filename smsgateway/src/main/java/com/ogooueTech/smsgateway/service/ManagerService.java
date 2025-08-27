package com.ogooueTech.smsgateway.service;

import com.ogooueTech.smsgateway.dtos.ManagerDTO;
import com.ogooueTech.smsgateway.enums.Role;
import com.ogooueTech.smsgateway.model.Manager;
import com.ogooueTech.smsgateway.model.Validation;
import com.ogooueTech.smsgateway.repository.ManagerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ManagerService implements UserDetailsService {
    @Autowired
    private  ManagerRepository managerRepository;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private ValidationService validationService;
    /* ---------- Mapping utilitaire simple ---------- */

    private ManagerDTO toDto(Manager e) {
        if (e == null) return null;
        ManagerDTO dto = new ManagerDTO();
        dto.setIdManager(e.getIdManager());
        dto.setNomManager(e.getNomManager());
        dto.setPrenomManager(e.getPrenomManager());
        dto.setEmail(e.getEmail());
        dto.setNumeroTelephoneManager(e.getNumeroTelephoneManager());
        dto.setRole(e.getRole());
        dto.setActif(e.isActif());
        // motDePasseManager: WRITE_ONLY -> on ne renvoie jamais
        return dto;
    }

    private Manager toEntity(ManagerDTO dto) {
        if (dto == null) return null;
        Manager e = new Manager();
        e.setNomManager(dto.getNomManager());
        e.setPrenomManager(dto.getPrenomManager());
        e.setEmail(dto.getEmail());
        e.setNumeroTelephoneManager(dto.getNumeroTelephoneManager());
        e.setRole(dto.getRole());
        if (dto.getMotDePasseManager() != null) {
            e.setMotDePasseManager(passwordEncoder.encode(dto.getMotDePasseManager()));
        }
        // actif: par défaut false dans l'entité
        return e;
    }

    private void updateEntityFromDto(ManagerDTO dto, Manager e) {
        if (dto.getNomManager() != null) e.setNomManager(dto.getNomManager());
        if (dto.getPrenomManager() != null) e.setPrenomManager(dto.getPrenomManager());
        if (dto.getEmail() != null) e.setEmail(dto.getEmail());
        if (dto.getNumeroTelephoneManager() != null) e.setNumeroTelephoneManager(dto.getNumeroTelephoneManager());
        if (dto.getRole() != null) e.setRole(dto.getRole());
        if (dto.getMotDePasseManager() != null) {
            e.setMotDePasseManager(passwordEncoder.encode(dto.getMotDePasseManager()));
        }
        if (dto.getActif() != null) e.setActif(dto.getActif());
    }

    /* ---------- Métiers ---------- */

    public ManagerDTO create(ManagerDTO dto) {
        if (dto == null) throw new IllegalArgumentException("Payload manquant");
        if (dto.getEmail() != null && managerRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Un manager avec cet email existe déjà");
        }

        // Rôle par défaut si absent
        if (dto.getRole() == null) {
            dto.setRole(Role.ADMIN);
        }

        Manager entity = toEntity(dto);

        // ➜ Génère l’ID 6 chiffres si absent
        if (entity.getIdManager() == null || entity.getIdManager().isBlank()) {
            entity.setIdManager(generateCustomId());
        }

        Manager saved = managerRepository.save(entity);

        // Déclenche un code d’activation
        validationService.enregister(saved);

        return toDto(saved);
    }


    // Compteur thread-safe ; valeur par défaut = 500000
    private static final java.util.concurrent.atomic.AtomicLong LAST_ID = new java.util.concurrent.atomic.AtomicLong(500000);

    @jakarta.annotation.PostConstruct
    public void initLastId() {
        // Optionnel : tenter de caler LAST_ID sur le max existant en base
        // (si tu as déjà des ID sous forme "000123", "500789", etc.)
        var all = managerRepository.findAll();
        long max = 500000L;
        for (Manager m : all) {
            try {
                if (m.getIdManager() != null && m.getIdManager().matches("\\d{6}")) {
                    long val = Long.parseLong(m.getIdManager());
                    if (val > max) max = val;
                }
            } catch (NumberFormatException ignored) {}
        }
        LAST_ID.set(max);
    }

    private String generateCustomId() {
        String id;
        do {
            long next = LAST_ID.incrementAndGet(); // thread-safe
            id = String.format("%06d", next);
            // On boucle si (très improbable) collision
        } while (managerRepository.existsById(id));
        return id;
    }

    @Transactional(readOnly = true)
    public List<ManagerDTO> findAll() {
        return managerRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ManagerDTO findById(String id) {
        Manager e = managerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Manager introuvable: " + id));
        return toDto(e);
    }

    public ManagerDTO patch(String id, ManagerDTO dto) {
        Manager e = managerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Manager introuvable: " + id));

        // Si l'email change, vérifier l'unicité
        if (dto.getEmail() != null && !dto.getEmail().equalsIgnoreCase(e.getEmail())
                && managerRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Un manager avec cet email existe déjà");
        }

        updateEntityFromDto(dto, e);
        return toDto(managerRepository.save(e));
    }

    public ManagerDTO activate(String id) {
        Manager e = managerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Manager introuvable: " + id));
        e.setActif(true);
        return toDto(managerRepository.save(e));
    }

    public ManagerDTO deactivate(String id) {
        Manager e = managerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Manager introuvable: " + id));
        e.setActif(false);
        return toDto(managerRepository.save(e));
    }

    public void delete(String id) {
        if (!managerRepository.existsById(id)) {
            throw new EntityNotFoundException("Manager introuvable: " + id);
        }
        managerRepository.deleteById(id);
    }


    public void activation(Map<String, String> activation) {
        Validation validation = validationService.lireEnFonctionDuCode(activation.get("code"));
        if (Instant.now().isAfter(validation.getExpiration())) {
            throw new RuntimeException("Votre code a expiré");
        }

        Manager ManagerActiver = managerRepository.findById(validation.getManager().getIdManager())
                .orElseThrow(() -> new RuntimeException("Utilisateur inconnu"));

        ManagerActiver.setActif(true);
        managerRepository.save(ManagerActiver);
    }

    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return this.managerRepository.findByEmail(username).orElseThrow (()
                -> new UsernameNotFoundException(
                "Aucun utilisateur ne conrespond à cet identifiant"
        ));
    }

}
