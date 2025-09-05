package com.ogooueTech.smsgateway.controller;

import com.ogooueTech.smsgateway.dtos.*;
import com.ogooueTech.smsgateway.enums.ExerciceStatus;
import com.ogooueTech.smsgateway.model.Exercice;
import com.ogooueTech.smsgateway.repository.ExerciceRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/V1/exercices")
public class ExerciceController {

    private final ExerciceRepository repo;

    public ExerciceController(ExerciceRepository repo) { this.repo = repo; }

    @PostMapping
    public ExerciceDto create(@RequestBody ExerciceCreateRequest body) {
        if (body.year() == null || body.year() < 2000) throw new IllegalArgumentException("year invalide");
        if (repo.existsByYear(body.year())) throw new IllegalStateException("Exercice déjà existant");
        var e = new Exercice();
        e.setYear(body.year());
        e.setStatus(ExerciceStatus.OPEN);
        return ExerciceDto.from(repo.save(e));
    }

    @PostMapping("/{year}/close")
    public ExerciceDto close(@PathVariable Integer year) {
        var e = repo.findByYear(year).orElseThrow(() -> new IllegalArgumentException("Exercice introuvable"));
        e.setStatus(ExerciceStatus.CLOSED);
        return ExerciceDto.from(repo.save(e));
    }

    @GetMapping
    public List<ExerciceDto> all() {
        return repo.findAll().stream().map(ExerciceDto::from).toList();
    }
}
