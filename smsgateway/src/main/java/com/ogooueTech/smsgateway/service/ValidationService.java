package com.ogooueTech.smsgateway.service;

import com.ogooueTech.smsgateway.model.Manager;
import com.ogooueTech.smsgateway.model.Validation;
import com.ogooueTech.smsgateway.repository.ValidationRipository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Random;
import java.util.UUID;

import static java.time.temporal.ChronoUnit.MINUTES;

@Service
public class ValidationService {
    @Autowired
    private ValidationRipository validationRipository;
    @Autowired
    private NotificationService notificationService;
    public void enregister(Manager manager) {
        Validation validation = new Validation();
        validation.setManager(manager);
        Instant creation = Instant.now();
        validation.setCreation(creation);
        Instant expiration = creation.plus(60, MINUTES);
        validation.setExpiration(expiration);

        Random random = new Random();
        int randomInteger = random.nextInt(999999);
        String code = String.format("%06d", randomInteger);

        validation.setCode(code);
        validation.setId("validation-" + UUID.randomUUID());
        this.validationRipository.save(validation);
        this.notificationService.envoyer(validation);
    }

    public void renvoyerCode(Manager manager) {
        Validation validation = validationRipository.findByManager(manager)
                .orElseThrow(() -> new RuntimeException("Aucun code trouvé pour cet utilisateur"));

        Instant now = Instant.now();
        if (validation.getExpiration().isBefore(now)) {
            // Créer un nouveau code
            int randomInteger = new Random().nextInt(999999);
            String newCode = String.format("%06d", randomInteger);

            validation.setCode(newCode);
            validation.setCreation(now);
            validation.setExpiration(now.plus(10, MINUTES));

            validationRipository.save(validation);
            notificationService.envoyer(validation);
        } else {
            throw new RuntimeException("Le code actuel est encore valide");
        }
    }

    public void renvoyerNouveauCode(Manager manager) {
        Validation validation = validationRipository.findByManager(manager)
                .orElseGet(() -> {
                    Validation v = new Validation();
                    v.setManager(manager);
                    return v;
                });

        Instant now = Instant.now();
        int randomInteger = new Random().nextInt(999999);
        String code = String.format("%06d", randomInteger);

        validation.setCode(code);
        validation.setCreation(now);
        validation.setExpiration(now.plus(10, MINUTES));

        validationRipository.save(validation);
        notificationService.envoyer(validation);
    }

    public Validation lireEnFonctionDuCode(String code) {
        return this.validationRipository.findByCode(code).orElseThrow(() ->
                new RuntimeException("votre code est invalide"));
    }

    public ValidationRipository getValidationRipository() {
        return validationRipository;
    }

    public void setValidationRipository(ValidationRipository validationRipository) {
        this.validationRipository = validationRipository;
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }

    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }
}

