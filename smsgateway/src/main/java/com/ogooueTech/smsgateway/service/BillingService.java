// src/main/java/com/ogooueTech/smsgateway/service/BillingService.java
package com.ogooueTech.smsgateway.service;

import com.ogooueTech.smsgateway.enums.ExerciceStatus;
import com.ogooueTech.smsgateway.enums.InvoiceStatus;
import com.ogooueTech.smsgateway.model.*;
import com.ogooueTech.smsgateway.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;

@Service
public class BillingService {

    private final ExerciceRepository exoRepo;
    private final BillingCalendarRepository calRepo;
    private final ClientRepository clientRepo;
    private final InvoiceRepository invoiceRepo;

    // prix par SMS (ex. 1.5 FCFA) — à remplacer par une source réelle (paramètre, table tarifs, etc.)
    private final BigDecimal defaultUnitPrice = new BigDecimal("1.5000");

    public BillingService(ExerciceRepository exoRepo,
                          BillingCalendarRepository calRepo,
                          ClientRepository clientRepo,
                          InvoiceRepository invoiceRepo) {
        this.exoRepo = exoRepo;
        this.calRepo = calRepo;
        this.clientRepo = clientRepo;
        this.invoiceRepo = invoiceRepo;
    }

    /** Génère les factures du mois (si le calendrier le prévoit) et remet les soldeNet à 0. */
    @Transactional
    public int generateMonthlyInvoices(int year, int month) {
        Exercice exo = exoRepo.findByYear(year)
                .orElseThrow(() -> new IllegalArgumentException("Exercice introuvable: " + year));
        if (exo.getStatus() != ExerciceStatus.OPEN) {
            throw new IllegalStateException("Exercice " + year + " non ouvert");
        }
        var cal = calRepo.findByExerciceAndMonth(exo, month)
                .orElseThrow(() -> new IllegalArgumentException("Calendrier manquant pour " + year + "-" + month));

        // Optionnel: vérifier que la date courante >= invoiceDate
        if (LocalDate.now().isBefore(cal.getInvoiceDate())) {
            throw new IllegalStateException("Trop tôt pour générer la facture du " + year + "-" + month);
        }

        // Récupération des clients POSTPAYE (impl simple: on filtre en mémoire)
        List<Client> all = clientRepo.findAll();
        int count = 0;
        for (Client c : all) {
            if (!isPostpayee(c)) continue;

            int smsCount = getSoldeNet(c); // conso du mois (accumulée)
            // Si rien consommé, on peut ignorer (ou générer une facture à 0 selon ta règle)
            if (smsCount <= 0) continue;

            var existing = invoiceRepo.findByClientAndExerciceYearAndMonth(c, year, month);
            if (existing.isPresent()) {
                var inv = existing.get();
                if (inv.getStatus() == InvoiceStatus.DRAFT) {
                    inv.setSmsCount(smsCount);
                    inv.setUnitPrice(defaultUnitPrice);
                    inv.setAmount(defaultUnitPrice.multiply(new BigDecimal(smsCount)));
                    invoiceRepo.save(inv);
                }
                // si déjà ISSUED/PAID/CANCELLED, on n’écrase pas
            } else {
                var inv = new Invoice();
                inv.setClient(c);
                inv.setExerciceYear(year);
                inv.setMonth(month);
                inv.setSmsCount(smsCount);
                inv.setUnitPrice(defaultUnitPrice);
                inv.setAmount(defaultUnitPrice.multiply(new BigDecimal(smsCount)));
                inv.setStatus(InvoiceStatus.DRAFT);
                invoiceRepo.save(inv);
            }

            // Remise à zéro du solde pour le nouveau mois
            setSoldeNet(c, 0);
            clientRepo.save(c);
            count++;
        }
        return count;
    }

    /* --- Helpers alignés avec ta classe Client (mêmes patterns que ton CreditService) --- */

    private boolean isPostpayee(Client c) {
        Object type = getTypeCompte(c);
        return type != null && "POSTPAYE".equalsIgnoreCase(String.valueOf(type));
    }

    private Object getTypeCompte(Client c) {
        try {
            return c.getClass().getMethod("getTypeCompte").invoke(c);
        } catch (Exception ignore) {
            try {
                return c.getClass().getMethod("getType_compte").invoke(c);
            } catch (Exception e) {
                throw new IllegalStateException("Client: getter typeCompte/type_compte introuvable");
            }
        }
    }

    private int getSoldeNet(Client c) {
        try {
            Object v = c.getClass().getMethod("getSoldeNet").invoke(c);
            return v == null ? 0 : ((Number)v).intValue();
        } catch (Exception ignore) {
            try {
                Object v = c.getClass().getMethod("getSolde_net").invoke(c);
                return v == null ? 0 : ((Number)v).intValue();
            } catch (Exception e) {
                throw new IllegalStateException("Client: getter soldeNet/solde_net introuvable");
            }
        }
    }

    private void setSoldeNet(Client c, int value) {
        try {
            c.getClass().getMethod("setSoldeNet", Integer.class).invoke(c, value);
        } catch (Exception ignore) {
            try {
                c.getClass().getMethod("setSolde_net", Integer.class).invoke(c, value);
            } catch (Exception e) {
                throw new IllegalStateException("Client: setter soldeNet/solde_net introuvable");
            }
        }
    }
}
