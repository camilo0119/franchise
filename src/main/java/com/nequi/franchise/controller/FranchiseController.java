package com.nequi.franchise.controller;

import com.nequi.franchise.dto.FranchiseRequestDTO;
import com.nequi.franchise.dto.FranchiseResponseDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
import com.nequi.franchise.service.FranchiseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/franchises")
@RequiredArgsConstructor
public class FranchiseController {

    private final FranchiseService franchiseService;

    @GetMapping
    public ResponseEntity<List<FranchiseResponseDTO>> getAllFranchises() {
        log.info("Solicitud GET para obtener todas las franquicias");
        List<FranchiseResponseDTO> franchises = franchiseService.findAll();
        log.debug("Retornando {} franquicias", franchises.size());
        return ResponseEntity.ok(franchises);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FranchiseResponseDTO> getFranchiseById(@PathVariable Long id) {
        log.info("Solicitud GET para obtener franquicia con ID: {}", id);
        FranchiseResponseDTO franchise = franchiseService.findById(id);
        log.debug("Franquicia encontrada: {}", franchise.getName());
        return ResponseEntity.ok(franchise);
    }

    @PostMapping
    public ResponseEntity<FranchiseResponseDTO> createFranchise(@Valid @RequestBody FranchiseRequestDTO request) {
        log.info("Solicitud POST para crear franquicia: {}", request.getName());
        FranchiseResponseDTO franchise = franchiseService.create(request);
        log.info("Franquicia creada exitosamente con ID: {}", franchise.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(franchise);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FranchiseResponseDTO> updateFranchise(@PathVariable Long id, @Valid @RequestBody FranchiseRequestDTO request) {
        log.info("Solicitud PUT para actualizar franquicia ID: {} a nombre: {}", id, request.getName());
        FranchiseResponseDTO franchise = franchiseService.update(id, request);
        log.info("Franquicia actualizada exitosamente con ID: {}", id);
        return ResponseEntity.ok(franchise);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFranchise(@PathVariable Long id) {
        log.info("Solicitud DELETE para eliminar franquicia con ID: {}", id);
        franchiseService.deleteById(id);
        log.info("Franquicia eliminada exitosamente con ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/name")
    public ResponseEntity<FranchiseResponseDTO> updateFranchiseName(@PathVariable Long id, @Valid @RequestBody NameUpdateRequestDTO request) {
        log.info("Solicitud PATCH para actualizar nombre de franquicia ID: {} a: {}", id, request.getName());
        FranchiseResponseDTO franchise = franchiseService.updateName(id, request);
        log.info("Nombre de franquicia actualizado exitosamente con ID: {}", id);
        return ResponseEntity.ok(franchise);
    }
}
