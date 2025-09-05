package com.ogooueTech.smsgateway.repository;

import com.ogooueTech.smsgateway.model.Exercice;
import com.ogooueTech.smsgateway.enums.ExerciceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ExerciceRepository extends JpaRepository<Exercice, UUID> {
    Optional<Exercice> findByYear(Integer year);
    boolean existsByYear(Integer year);
    long countByStatus(ExerciceStatus status);
}
