package com.ogooueTech.smsgateway.repository;

import com.ogooueTech.smsgateway.enums.StatutCompte;
import com.ogooueTech.smsgateway.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, String> {
    boolean existsByEmail(String email);
    boolean existsByCleApi(String cleApi);
    Optional<Client> findByEmail(String email);
    Optional<Client> findByCleApi(String cleApi); // <-- AJOUT
}


