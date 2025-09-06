package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.dtos.ChangePasswordRequest;
import com.ogooueTech.smsgateway.dtos.ClientDTO;
import com.ogooueTech.smsgateway.dtos.SoldeNetResponse;
import com.ogooueTech.smsgateway.service.ClientService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/V1/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    /** Création par un manager : génère une clé API et l’envoie par email au client */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')") // ou hasAnyRole('ADMIN','MANAGER') selon ton besoin
    public ResponseEntity<ClientDTO> createByManager(@Valid @RequestBody ClientDTO body) {
        ClientDTO saved = clientService.createByManager(body);
        return ResponseEntity
                .created(URI.create("/api/V1/clients/" + saved.getIdclients()))
                .body(saved);
    }

    /**
     * Endpoint pour modifier le mot de passe d'un client
     * @param clientId id du client
     * @param request payload contenant oldPassword et newPassword
     */
    @PatchMapping("/{clientId}/password")
    public ResponseEntity<?> changePassword(
            @PathVariable String clientId,
            @Valid @RequestBody ChangePasswordRequest request) {

        try {
            clientService.changePassword(clientId, request.getOldPassword(), request.getNewPassword());
            return ResponseEntity.ok("Mot de passe mis à jour avec succès");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur serveur : " + e.getMessage());
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ClientDTO>> findAll() {
        return ResponseEntity.ok(clientService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClientDTO> findById(@PathVariable String id) {
        return ResponseEntity.ok(clientService.findById(id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClientDTO> patch(@PathVariable String id, @RequestBody ClientDTO body) {
        return ResponseEntity.ok(clientService.patch(id, body));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        clientService.delete(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}/apikey")
    public ResponseEntity<?> getApiKey(@PathVariable String id) {
        try {
            String apiKey = clientService.getApiKeyByClientId(id);
            return ResponseEntity.ok(Map.of("clientId", id, "apiKey", apiKey));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Erreur serveur", "details", ex.getMessage()));
        }
    }

    /** Par ID technique client (idclients) */
    @GetMapping("/{id}/solde-net")
    public ResponseEntity<SoldeNetResponse> getSoldeNetById(@PathVariable String id) {
        return ResponseEntity.ok(clientService.getSoldeNetDtoByClientId(id));
    }

}
