package com.ogooueTech.smsgateway.controller;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.ogooueTech.smsgateway.model.ClientsContacts;
import com.ogooueTech.smsgateway.service.ClientsContactsService;
import com.ogooueTech.smsgateway.service.ClientsContactsService.ImportReportxls;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping(value = "/api/V1/contacts", produces = MediaType.APPLICATION_JSON_VALUE)
@Validated
public class ClientsContactsController {

    private final ClientsContactsService service;

    public ClientsContactsController(ClientsContactsService service) {
        this.service = service;
    }

    /* ---------- Create (ajouter un contact dans un groupe) ---------- */
    @PostMapping(value = "/create", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClientsContacts> create(@Valid @RequestBody CreateContactRequest req) {
        ClientsContacts saved = service.addToGroup(req.groupId(), req.number(), req.name());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getIdClientsContacts())
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    /* ---------- NEW: List ALL contacts ---------- */
    @GetMapping
    public ResponseEntity<List<ClientsContacts>> listAll() {
        return ResponseEntity.ok(service.listAll());
    }

    /* ---------- Get one (UUID) ---------- */
    // Contrainte regex pour éviter de “matcher” /group/... ou /import/...
    @GetMapping("/{id:[0-9a-fA-F\\-]{36}}")
    public ResponseEntity<ClientsContacts> getById(@PathVariable String id) {
        return ResponseEntity.ok(service.get(id));
    }

    /* ---------- List by group ---------- */
    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<ClientsContacts>> listByGroup(@PathVariable("groupId") @NotBlank String groupId) {
        return ResponseEntity.ok(service.listByGroup(groupId));
    }

    /* ---------- Patch (modifier numéro/nom) ---------- */
    @PatchMapping(value = "/{id:[0-9a-fA-F\\-]{36}}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClientsContacts> patch(@PathVariable String id,
                                                 @Valid @RequestBody PatchContactRequest req) {
        return ResponseEntity.ok(service.patch(id, req.number(), req.name()));
    }

    /* ---------- Delete ---------- */
    @DeleteMapping("/{id:[0-9a-fA-F\\-]{36}}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    /* ---------- Move (déplacer un contact vers un autre groupe du même client) ---------- */
    @PostMapping(value = "/{contactId:[0-9a-fA-F\\-]{36}}/move", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ClientsContacts> move(@PathVariable String contactId,
                                                @Valid @RequestBody MoveRequest req) {
        ClientsContacts moved = service.move(contactId, req.targetGroupId());
        return ResponseEntity.ok(moved);
    }

    /* ---------- Import CSV (multipart) ---------- */
    @PostMapping(value = "/import/{groupId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportReportxls> importCsv(@PathVariable String groupId,
                                                     @RequestPart("file") MultipartFile file) throws IOException {
        ImportReportxls report = service.importCsvToGroup(groupId, file.getInputStream(), StandardCharsets.UTF_8);
        return ResponseEntity.ok(report);
    }

    @PostMapping(value = "/import-xlsx/{groupId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClientsContactsService.ImportReport> importXlsx(@PathVariable String groupId,
                                                                          @RequestPart("file") MultipartFile file) throws IOException {
        ClientsContactsService.ImportReport report = service.importXlsxToGroup(groupId, file.getInputStream());
        return ResponseEntity.ok(report);
    }



    /* ===================== DTOs ===================== */

    public record CreateContactRequest(
            @NotBlank
            @JsonAlias({"group_id", "id_clients_groups", "idGroup", "group"})
            String groupId,
            @NotBlank String number,
            String name
    ) {}

    public record PatchContactRequest(String number, String name) {}

    public record MoveRequest(
            @NotBlank
            @JsonAlias({"target_group_id", "targetGroup", "groupId"})
            String targetGroupId
    ) {}
}
