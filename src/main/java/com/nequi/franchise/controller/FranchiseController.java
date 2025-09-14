package com.nequi.franchise.controller;

import com.nequi.franchise.dto.FranchiseRequestDTO;
import com.nequi.franchise.dto.FranchiseResponseDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
import com.nequi.franchise.service.FranchiseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Franchises", description = "API para gestión de franquicias")
public class FranchiseController {

    private final FranchiseService franchiseService;

    @GetMapping
    @Operation(summary = "Obtener todas las franquicias", description = "Retorna una lista de todas las franquicias con sus sucursales y productos")
    public ResponseEntity<List<FranchiseResponseDTO>> getAllFranchises() {
        log.info("Solicitud GET para obtener todas las franquicias");
        List<FranchiseResponseDTO> franchises = franchiseService.findAll();
        log.debug("Retornando {} franquicias", franchises.size());
        return ResponseEntity.ok(franchises);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener franquicia por ID", description = "Retorna una franquicia específica con sus sucursales y productos")
    public ResponseEntity<FranchiseResponseDTO> getFranchiseById(@PathVariable Long id) {
        log.info("Solicitud GET para obtener franquicia con ID: {}", id);
        FranchiseResponseDTO franchise = franchiseService.findById(id);
        log.debug("Franquicia encontrada: {}", franchise.getName());
        return ResponseEntity.ok(franchise);
    }

    @PostMapping
    @Operation(summary = "Crear nueva franquicia", description = "Crea una nueva franquicia en el sistema")
    public ResponseEntity<FranchiseResponseDTO> createFranchise(@Valid @RequestBody FranchiseRequestDTO request) {
        log.info("Solicitud POST para crear franquicia: {}", request.getName());
        FranchiseResponseDTO franchise = franchiseService.create(request);
        log.info("Franquicia creada exitosamente con ID: {}", franchise.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(franchise);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar franquicia", description = "Actualiza completamente una franquicia existente")
    public ResponseEntity<FranchiseResponseDTO> updateFranchise(@PathVariable Long id, @Valid @RequestBody FranchiseRequestDTO request) {
        log.info("Solicitud PUT para actualizar franquicia ID: {} a nombre: {}", id, request.getName());
        FranchiseResponseDTO franchise = franchiseService.update(id, request);
        log.info("Franquicia actualizada exitosamente con ID: {}", id);
        return ResponseEntity.ok(franchise);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar franquicia", description = "Elimina una franquicia del sistema")
    public ResponseEntity<Void> deleteFranchise(@PathVariable Long id) {
        log.info("Solicitud DELETE para eliminar franquicia con ID: {}", id);
        franchiseService.deleteById(id);
        log.info("Franquicia eliminada exitosamente con ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/name")
    @Operation(summary = "Actualizar nombre de franquicia", description = "Actualiza únicamente el nombre de una franquicia")
    public ResponseEntity<FranchiseResponseDTO> updateFranchiseName(@PathVariable Long id, @Valid @RequestBody NameUpdateRequestDTO request) {
        log.info("Solicitud PATCH para actualizar nombre de franquicia ID: {} a: {}", id, request.getName());
        FranchiseResponseDTO franchise = franchiseService.updateName(id, request);
        log.info("Nombre de franquicia actualizado exitosamente con ID: {}", id);
        return ResponseEntity.ok(franchise);
    }
}
