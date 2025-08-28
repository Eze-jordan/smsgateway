package com.ogooueTech.smsgateway.controller;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.ogooueTech.smsgateway.model.ClientsContacts;
import com.ogooueTech.smsgateway.service.ClientsContactsService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/V1/contacts", produces = MediaType.APPLICATION_JSON_VALUE)

@Validated
public class ClientsContactsController {

    private final ClientsContactsService service;

    public ClientsContactsController(ClientsContactsService service) {
        this.service = service;
    }

    /* ---------- Create ---------- */
    @PostMapping(value = "/create", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClientsContacts> create(@Valid @RequestBody CreateContactRequest req) {
        ClientsContacts saved = service.addToGroup(req.groupId(), req.number(), req.name());
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getIdClientsContacts())
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    /* ---------- List by group ---------- */
    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<ClientsContacts>> listByGroup(@PathVariable("groupId") @NotBlank String groupId) {
        return ResponseEntity.ok(service.listByGroup(groupId));
    }

    /* ---------- Get one ---------- */
    @GetMapping("/{id}")
    public ResponseEntity<ClientsContacts> get(@PathVariable String id) {
        return ResponseEntity.ok(service.get(id));
    }

    /* ---------- Patch ---------- */
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClientsContacts> patch(@PathVariable String id,
                                                 @Valid @RequestBody PatchContactRequest req) {
        return ResponseEntity.ok(service.patch(id, req.number(), req.name()));
    }

    /* ---------- Delete ---------- */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- Payloads ----------
    public record CreateContactRequest(
            @NotBlank
            @JsonAlias({"group_id", "id_clients_groups", "idGroup", "group"})
            String groupId,
            @NotBlank String number,
            String name
    ) {}

    public record PatchContactRequest(
            String number,
            String name
    ) {}
}
