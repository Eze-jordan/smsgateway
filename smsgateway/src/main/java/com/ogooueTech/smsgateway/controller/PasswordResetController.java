package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.dtos.ForgotPasswordRequest;
import com.ogooueTech.smsgateway.dtos.ResetPasswordRequest;
import com.ogooueTech.smsgateway.service.ClientPasswordResetService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/V1/password")
public class PasswordResetController {

    private final ClientPasswordResetService resetService;

    public PasswordResetController(ClientPasswordResetService resetService) {
        this.resetService = resetService;
    }

    /** Étape 1 */
    @PostMapping("/forgot")
    public ResponseEntity<?> forgot(@Valid @RequestBody ForgotPasswordRequest request) {
        // Réponse générique = anti-énumération d’emails
        try {
            resetService.forgotPassword(request);
        } catch (Exception ignored) {}
        return ResponseEntity.ok("Si un compte existe pour cet email, un message a été envoyé.");
    }

    @PostMapping("/reset")
    public ResponseEntity<?> reset(
            @RequestParam String token,                  // token dans l’URL
            @Valid @RequestBody ResetPasswordRequest request // newPassword dans le body
    ) {
        try {
            resetService.resetPassword(token, request.getNewPassword());
            return ResponseEntity.ok("Mot de passe réinitialisé avec succès");
        } catch (IllegalArgumentException | EntityNotFoundException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(500).body("Erreur serveur : " + ex.getMessage());
        }
    }

}
