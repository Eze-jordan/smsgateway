package com.ogooueTech.smsgateway.service;

import com.ogooueTech.smsgateway.model.Client;
import com.ogooueTech.smsgateway.model.Manager;
import com.ogooueTech.smsgateway.model.Validation;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class NotificationService {
    JavaMailSender javaMailSender;
    // 🔑 injection de l'URL du front (par défaut = app.mondomaine.com si rien n’est défini)
    @Value("${app.frontend.reset-url.client}")
    private String resetPasswordUrlClient;

    @Value("${app.frontend.reset-url.manager}")
    private String resetPasswordUrlManager;

    public NotificationService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    public void envoyer(Validation validation) {
        MimeMessage message = javaMailSender.createMimeMessage();

        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("notify@eservices-gabon.com");
            helper.setTo(validation.getManager().getEmail());
            helper.setSubject("Votre code d'activation");

            String htmlContent = """
            <div style="font-family: Arial, sans-serif; background-color: #f9f9f9; padding: 30px;">
                <div style="max-width: 600px; margin: auto; background: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1);">
                    <h2 style="text-align: center; color: #2c3e50;">Activation de compte</h2>
                    <p>Bonjour M/Mme/Mlle.<strong>%s</strong>,</p>
                    <p>Merci de vous être inscrit sur SMS-GATEWAY.</p>
                    <p>Voici votre code d'activation :</p>
                    <div style="text-align: center; font-size: 24px; font-weight: bold; margin: 20px 0; background: #eef; padding: 15px; border-radius: 5px;">%s</div>
                    <p>⏳ Ce code est valable pendant 60 minutes.</p>
                    <p style="color: #888; font-size: 12px; text-align: center;">
                        Si vous n'avez pas demandé cette inscription, veuillez ignorer ce message.
                    </p>
                    <p style="text-align: center; color: #aaa; margin-top: 20px;">— SMS-GATEWAY</p>
                </div>
            </div>
        """.formatted(validation.getManager().getNomManager(), validation.getCode());

            helper.setText(htmlContent, true);
            javaMailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    /** Envoie au client son ID, son email, son MDP temporaire et sa clé API */
    public void envoyerAccesClient(Client client, String rawPassword) {
        MimeMessage message = javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("notify@eservices-gabon.com");
            helper.setTo(client.getEmail());
            helper.setSubject("Vos accès SMS-GATEWAY");

            String html = """
            <div style="font-family: Arial, sans-serif; background-color: #f9f9f9; padding: 30px;">
              <div style="max-width: 600px; margin: auto; background: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1);">
                <h2 style="text-align: center; color: #2c3e50;">Bienvenue sur SMS-GATEWAY</h2>
                <p>Bonjour <strong>%s</strong>,</p>
                <p>Votre compte a été créé par notre équipe.</p>

                <p><strong>Vos informations :</strong></p>
                <ul>
                  <li><strong>ID Client :</strong> %s</li>
                  <li><strong>Email :</strong> %s</li>
                  <li><strong>Mot de passe (temporaire) :</strong> %s</li>
                </ul>

                <p>⚠️ Par sécurité, veuillez changer votre mot de passe à la première connexion.</p>

                <p style="color: #888; font-size: 12px; text-align: center;">
                  Si vous n'êtes pas à l'origine de cette création, ignorez ce message.
                </p>
                <p style="text-align: center; color: #aaa; margin-top: 20px;">— SMS-GATEWAY</p>
              </div>
            </div>
            """.formatted(
                    client.getRaisonSociale() != null ? client.getRaisonSociale() : "Client",
                    client.getIdclients(),
                    client.getEmail(),
                    rawPassword
            );

            helper.setText(html, true);
            javaMailSender.send(message);
        } catch (jakarta.mail.MessagingException e) {
            e.printStackTrace();
        }
    }

    public void envoyerResetClient(Client client, String token) {
        try {
            String link = resetPasswordUrlClient + "?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);

            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("notify@eservices-gabon.com");
            helper.setTo(client.getEmail());
            helper.setSubject("Réinitialisation de votre mot de passe");

            String html = """
                        <h2>Réinitialisation de mot de passe</h2>
                        <p>Bonjour %s,</p>
                        <p>Vous pouvez réinitialiser votre mot de passe en cliquant sur le lien ci-dessous :</p>
                        <p><a href="%s">%s</a></p>
                        <p>Ce lien est valable pendant une durée limitée.</p>
                    """.formatted(
                    client.getRaisonSociale() != null ? client.getRaisonSociale() : "Client",
                    link, link
            );

            helper.setText(html, true);
            javaMailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
    public void envoyerResetManager(Manager manager, String token) {
        try {
            String link = resetPasswordUrlManager + "?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);

            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("notify@eservices-gabon.com");
            helper.setTo(manager.getEmail());
            helper.setSubject("Réinitialisation de votre mot de passe Manager");

            String html = """
            <h2>Réinitialisation du mot de passe</h2>
            <p>Bonjour %s %s,</p>
            <p>Cliquez sur le lien ci-dessous pour réinitialiser votre mot de passe :</p>
            <p><a href="%s">%s</a></p>
            <p>⏳ Ce lien est valable pendant une durée limitée.</p>
        """.formatted(manager.getNomManager(), manager.getPrenomManager(), link, link);

            helper.setText(html, true);
            javaMailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }


}
