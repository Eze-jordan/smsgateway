package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.enums.SmsType;
import com.ogooueTech.smsgateway.model.SmsMessage;
import com.ogooueTech.smsgateway.service.SmsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "/api/V1/sms", produces = "application/json")
public class SmsController {

    private final SmsService smsService;
    public SmsController(SmsService smsService) { this.smsService = smsService; }

    @PostMapping(path = "/unides", consumes = "application/json")
    public ResponseEntity<?> unides(@RequestHeader("X-API-Key") String apiKey,
                                    @RequestBody UnidesRequest req) {
        try {
            if (req == null || isBlank(req.clientId()) || isBlank(req.emetteur())
                    || isBlank(req.destinataire()) || isBlank(req.corps())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Champs requis manquants"));
            }

            // 1) Valider la clé et l’appartenance
            var client = smsService.assertApiKey(apiKey, req.clientId());

            // 2) Créer + envoyer
            SmsMessage sms = smsService.createUnides(client.getIdclients(), req.emetteur(), req.destinataire(), req.corps());
            smsService.envoyerImmediate(sms);

            return ResponseEntity
                    .created(URI.create("/api/V1/sms/" + sms.getRef()))
                    .body(Map.of("ref", sms.getRef(), "type", SmsType.UNIDES.name(), "statut", sms.getStatut().name()));
        } catch (IllegalArgumentException ex) {
            String msg = ex.getMessage();
            int status = ("Clé API requise".equals(msg) || "Clé API invalide".equals(msg) || msg.startsWith("Clé API non"))
                    ? 401 : 400;
            return ResponseEntity.status(status).body(Map.of("error", msg));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Erreur serveur", "details", ex.getMessage()));
        }
    }

    @PostMapping(path = "/muldes", consumes = "application/json")
    public ResponseEntity<?> muldes(@RequestHeader("X-API-Key") String apiKey,
                                    @RequestBody MuldesRequest req) {
        try {
            if (req == null || isBlank(req.clientId()) || isBlank(req.emetteur())
                    || req.numeros() == null || req.numeros().isEmpty()
                    || isBlank(req.corps())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Champs requis manquants"));
            }

            var client = smsService.assertApiKey(apiKey, req.clientId());
            var sms = smsService.createMuldes(client.getIdclients(), req.emetteur(), req.numeros(), req.corps());
            smsService.envoyerImmediate(sms);

            return ResponseEntity
                    .created(URI.create("/api/V1/sms/" + sms.getRef()))
                    .body(Map.of("ref", sms.getRef(), "type", SmsType.MULDES.name(), "statut", sms.getStatut().name()));
        } catch (IllegalArgumentException ex) {
            String msg = ex.getMessage();
            int status = ("Clé API requise".equals(msg) || "Clé API invalide".equals(msg) || msg.startsWith("Clé API non"))
                    ? 401 : 400;
            return ResponseEntity.status(status).body(Map.of("error", msg));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Erreur serveur", "details", ex.getMessage()));
        }
    }

    @PostMapping(path = "/muldesp", consumes = "application/json")
    public ResponseEntity<?> muldesp(@RequestHeader("X-API-Key") String apiKey,
                                     @RequestBody MuldespRequest req) {
        try {
            if (req == null || isBlank(req.clientId()) || isBlank(req.emetteur())
                    || req.numeros() == null || req.numeros().isEmpty()
                    || isBlank(req.corps())
                    || req.dateDebut() == null || req.nbParJour() == null
                    || req.intervalleMinutes() == null || req.dateFin() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Paramètres de planification manquants"));
            }

            var client = smsService.assertApiKey(apiKey, req.clientId());

            SmsMessage sms = smsService.createMuldesp(
                    client.getIdclients(), req.emetteur(), req.numeros(), req.corps(),
                    req.dateDebut(), req.nbParJour(), req.intervalleMinutes(), req.dateFin()
            );

            return ResponseEntity
                    .created(URI.create("/api/V1/sms/" + sms.getRef()))
                    .body(Map.of(
                            "ref", sms.getRef(),
                            "type", SmsType.MULDESP.name(),
                            "statut", sms.getStatut().name(),
                            "prochaineHeureEnvoi", sms.getProchaineHeureEnvoi()
                    ));
        } catch (IllegalArgumentException ex) {
            String msg = ex.getMessage();
            int status = ("Clé API requise".equals(msg) || "Clé API invalide".equals(msg) || msg.startsWith("Clé API non"))
                    ? 401 : 400;
            return ResponseEntity.status(status).body(Map.of("error", msg));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Erreur serveur", "details", ex.getMessage()));
        }
    }

    /* ===== DTOs ===== */
    public record UnidesRequest(String clientId, String emetteur, String destinataire, String corps) {}
    public record MuldesRequest(String clientId, String emetteur, List<String> numeros, String corps) {}
    public record MuldespRequest(
            String clientId,
            String emetteur,
            List<String> numeros,
            String corps,
            LocalDateTime dateDebut,
            Integer nbParJour,
            Integer intervalleMinutes,
            LocalDateTime dateFin
    ) {}

    /* ===== Helpers ===== */
    private boolean isBlank(String s) { return s == null || s.isBlank(); }

    /** Convertit l’absence de X-API-Key en 401 (au lieu d’un 400 générique). */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<?> onMissingHeader(MissingRequestHeaderException ex) {
        if ("X-API-Key".equals(ex.getHeaderName())) {
            return ResponseEntity.status(401).body(Map.of("error", "Clé API requise"));
        }
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
