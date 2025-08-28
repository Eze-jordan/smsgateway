package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.model.ClientsContacts;
import com.ogooueTech.smsgateway.service.ClientsContactsService;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/V1")
@RequiredArgsConstructor
public class ClientsContactsController {

    private final ClientsContactsService service;

    @PostMapping("/groups/{groupId}/contacts")
    public ResponseEntity<ClientsContacts> addToGroup(@PathVariable String groupId,
                                                      @RequestBody CreateContactRequest req) {
        var saved = service.addToGroup(groupId, req.getContactNumber(), req.getContactName());
        return ResponseEntity.created(URI.create("/api/V1/contacts/" + saved.getIdClientsContacts())).body(saved);
    }

    @GetMapping("/groups/{groupId}/contacts")
    public ResponseEntity<List<ClientsContacts>> listByGroup(@PathVariable String groupId) {
        return ResponseEntity.ok(service.listByGroup(groupId));
    }

    @GetMapping("/contacts/{contactId}")
    public ResponseEntity<ClientsContacts> get(@PathVariable String contactId) {
        return ResponseEntity.ok(service.get(contactId));
    }

    @PatchMapping("/contacts/{contactId}")
    public ResponseEntity<ClientsContacts> patch(@PathVariable String contactId,
                                                 @RequestBody PatchContactRequest req) {
        return ResponseEntity.ok(service.patch(contactId, req.getContactNumber(), req.getContactName()));
    }

    @DeleteMapping("/contacts/{contactId}")
    public ResponseEntity<Void> delete(@PathVariable String contactId) {
        service.delete(contactId);
        return ResponseEntity.noContent().build();
    }

    // ---------- Payloads ----------
    @Data
    public static class CreateContactRequest {
        @NotBlank
        private String contactNumber;
        private String contactName;
    }

    @Data
    public static class PatchContactRequest {
        private String contactNumber;
        private String contactName;
    }
}
