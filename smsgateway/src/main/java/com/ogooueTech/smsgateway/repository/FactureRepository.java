package com.ogooueTech.smsgateway.repository;

import com.ogooueTech.smsgateway.model.Client;
import com.ogooueTech.smsgateway.model.Facture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface FactureRepository extends JpaRepository<Facture, String> {
    Optional<Facture> findByClientAndDateDebutAndDateFin(Client client, LocalDate dateDebut, LocalDate dateFin);
}