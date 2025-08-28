package com.ogooueTech.smsgateway.controller;


import com.ogooueTech.smsgateway.model.ClientsGroups;
import com.ogooueTech.smsgateway.service.ClientsGroupsService;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/V1/groups")
@RequiredArgsConstructor
public class ContactGroupeController {

    private final ClientsGroupsService service;

    @PostMapping("/create")
    public ResponseEntity<ClientsGroups> create(@RequestBody CreateGroupRequest req) {
        ClientsGroups saved = service.create(req.getClientId(), req.getNom(), req.getDescription());
        return ResponseEntity.created(URI.create("/api/V1/groups/" + saved.getIdClientsGroups())).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<ClientsGroups>> listByClient(@RequestParam("clientId") String clientId) {
        return ResponseEntity.ok(service.listByClient(clientId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientsGroups> get(@PathVariable String id) {
        return ResponseEntity.ok(service.get(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClientsGroups> patch(@PathVariable String id, @RequestBody PatchGroupRequest req) {
        return ResponseEntity.ok(service.patch(id, req.getNom(), req.getDescription()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- Payloads ----------
    @Data
    public static class CreateGroupRequest {
        @NotBlank
        private String clientId;
        @NotBlank
        private String nom;
        private String description;
    }

    @Data
    public static class PatchGroupRequest {
        private String nom;
        private String description;
    }
}
