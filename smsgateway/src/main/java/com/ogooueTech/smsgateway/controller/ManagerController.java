package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.dtos.ManagerDTO;
import com.ogooueTech.smsgateway.model.Manager;
import com.ogooueTech.smsgateway.repository.ManagerRepository;
import com.ogooueTech.smsgateway.service.ManagerService;
import com.ogooueTech.smsgateway.service.ValidationService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/V1/managers")
public class ManagerController {
    @Autowired
    private  ManagerService managerService;
    @Autowired
    private  ManagerRepository managerRepository;
    @Autowired
    private  ValidationService validationService;

    @PostMapping("/create")
    public ResponseEntity<ManagerDTO> create(@Valid @RequestBody ManagerDTO body) {
        ManagerDTO manager = managerService.create(body);
        return ResponseEntity
                .created(URI.create("/api/managers/" + manager.getIdManager()))
                .body(manager);
    }

    @PostMapping("/activation")
    @Operation(
            summary = "Activer un compte",
            description = "Active le compte d'une structure sanitaire via un code OTP."
    )
    public ResponseEntity<String> activation(@RequestBody Map<String, String> activation) {
        try {
            this.managerService.activation(activation);
            return ResponseEntity.ok("Compte activé avec succès.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<ManagerDTO>> findAll() {
        return ResponseEntity.ok(managerService.findAll());
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(@RequestBody ManagerDTO dto) {
        Manager manager = managerRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        validationService.renvoyerCode(manager);
        return ResponseEntity.ok("Nouveau code envoyé");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ManagerDTO> findById(@PathVariable String id) {
        return ResponseEntity.ok(managerService.findById(id));
    }

    /** Mise à jour partielle : envoie seulement les champs à modifier */
    @PatchMapping("/{id}")
    public ResponseEntity<ManagerDTO> patch(@PathVariable String id, @RequestBody ManagerDTO body) {
        return ResponseEntity.ok(managerService.patch(id, body));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ManagerDTO> activate(@PathVariable String id) {
        return ResponseEntity.ok(managerService.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ManagerDTO> deactivate(@PathVariable String id) {
        return ResponseEntity.ok(managerService.deactivate(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        managerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
