package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.dtos.ResetPasswordRequest;
import com.ogooueTech.smsgateway.service.ManagerPasswordResetService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/V1/manager/password")
public class ManagerPasswordResetController {

    private final ManagerPasswordResetService resetService;

    public ManagerPasswordResetController(ManagerPasswordResetService resetService) {
        this.resetService = resetService;
    }

    @PostMapping("/forgot")
    public ResponseEntity<?> forgot(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        resetService.forgotPassword(email);
        return ResponseEntity.ok("Si un compte manager existe pour cet email, un message a été envoyé.");
    }


    @PostMapping("/reset")
    public ResponseEntity<?> reset(
            @RequestParam String token,
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        try {
            resetService.resetPassword(token, request.getNewPassword());
            return ResponseEntity.ok("Mot de passe manager réinitialisé avec succès");
        } catch (IllegalArgumentException | EntityNotFoundException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(500).body("Erreur serveur : " + ex.getMessage());
        }
    }
}


