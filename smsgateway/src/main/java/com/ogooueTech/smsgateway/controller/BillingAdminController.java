package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.dtos.CreateExerciceRequest;
import com.ogooueTech.smsgateway.enums.StatutExercice;
import com.ogooueTech.smsgateway.model.CalendrierFacturation;
import com.ogooueTech.smsgateway.model.Exercice;
import com.ogooueTech.smsgateway.repository.CalendrierFacturationRepository;
import com.ogooueTech.smsgateway.repository.ExerciceRepository;
import com.ogooueTech.smsgateway.service.FacturationService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/V1/billing")
public class BillingAdminController {

    private final ExerciceRepository exerciceRepository;
    private final CalendrierFacturationRepository calendrierRepository;
    private final FacturationService facturationService;

    // Valeur par défaut si aucun prix n'est fourni en paramètre
    @Value("${app.billing.sms-price:0.020}")
    private BigDecimal defaultPrixUnitaire;

    public BillingAdminController(ExerciceRepository exerciceRepository, CalendrierFacturationRepository calendrierRepository, FacturationService facturationService) {
        this.exerciceRepository = exerciceRepository;
        this.calendrierRepository = calendrierRepository;
        this.facturationService = facturationService;
    }

    /**
     * Crée un exercice (annee, statut OUVERT) et génère les 12 lignes de calendrier.
     * Pour chaque mois m:
     *  - dateDebut = 1er jour du mois m
     *  - dateFin   = dernier jour du mois m
     *  - dateFacture = jour 'invoiceDayOfNextMonth' du mois (m+1)
     */
    @PostMapping("/exercices")
    @Transactional
    public ResponseEntity<List<CalendrierFacturation>> createExerciceWithCalendar(
            @Valid @RequestBody CreateExerciceRequest req
    ) {
        int annee = req.getAnnee();
        int invoiceDay = req.getInvoiceDayOfNextMonth() == null ? 1 : req.getInvoiceDayOfNextMonth();

        Exercice existing = exerciceRepository.findByAnneeAndStatut(annee, StatutExercice.OUVERT).orElse(null);

        if (existing != null && Boolean.TRUE.equals(req.getOverwriteIfExists())) {
            // purge calendrier existant
            calendrierRepository.findByExerciceOrderByMoisAsc(existing)
                    .forEach(calendrierRepository::delete);
            // rebuild
            buildCalendarForYear(existing, invoiceDay);
            var rows = calendrierRepository.findByExerciceOrderByMoisAsc(existing);
            return ResponseEntity.ok(rows);
        }

        if (existing != null) {
            throw new IllegalStateException("Un exercice OUVERT existe déjà pour l'année " + annee +
                    " (utilise overwriteIfExists=true pour régénérer le calendrier).");
        }

        Exercice ex = new Exercice();
        ex.setAnnee(annee);
        ex.setStatut(StatutExercice.OUVERT);
        ex = exerciceRepository.save(ex);

        // ⬇️ important : construire le calendrier ⬇️
        buildCalendarForYear(ex, invoiceDay);

        var rows = calendrierRepository.findByExerciceOrderByMoisAsc(ex);
        return ResponseEntity.ok(rows);
    }


    /**
     * Déclenche la génération des factures pour (annee, mois).
     * Si prixUnitaire est omis -> utilise la valeur par défaut app.billing.sms-price.
     */
    @PostMapping("/generer")
    public ResponseEntity<?> genererFactures(
            @RequestParam int annee,
            @RequestParam int mois
    ) {
        var result = facturationService.genererFacturesMensuelles(annee, mois);
        return ResponseEntity.ok(result);
    }
    /**
     * (Bonus pratique) Visualiser le calendrier d'une année ouverte.
     */
    @GetMapping("/exercices/{annee}/calendrier")
    public ResponseEntity<List<CalendrierFacturation>> getCalendrier(@PathVariable int annee) {
        var ex = exerciceRepository.findByAnneeAndStatut(annee, StatutExercice.OUVERT)
                .orElseThrow(() -> new IllegalStateException("Exercice " + annee + " non trouvé ou non OUVERT"));
        var all = calendrierRepository.findByExerciceOrderByMoisAsc(ex);
        return ResponseEntity.ok(all);
    }

    /* ----------------------- Helpers ----------------------- */

    private void buildCalendarForYear(Exercice ex, int invoiceDayOfNextMonth) {
        int year = ex.getAnnee();
        for (int m = 1; m <= 12; m++) {
            LocalDate start = LocalDate.of(year, m, 1);
            LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

            // Jour de facture = "invoiceDayOfNextMonth" dans le mois suivant
            LocalDate monthAfter = end.plusMonths(1).withDayOfMonth(1);
            int maxDayNextMonth = monthAfter.lengthOfMonth();
            int safeDay = Math.min(invoiceDayOfNextMonth, maxDayNextMonth);
            LocalDate invoiceDate = monthAfter.withDayOfMonth(safeDay);

            CalendrierFacturation row = new CalendrierFacturation();
            row.setExercice(ex);
            row.setMois(m);
            row.setDateDebutConsommation(start);
            row.setDateFinConsommation(end);
            row.setDateGenerationFacture(invoiceDate);

            calendrierRepository.save(row);
        }
    }
}
