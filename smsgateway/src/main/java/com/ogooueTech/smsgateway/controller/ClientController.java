package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.dtos.ClientDTO;
import com.ogooueTech.smsgateway.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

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
}
