package com.nequi.franchise.controller;

import com.nequi.franchise.dto.BranchRequestDTO;
import com.nequi.franchise.dto.BranchResponseDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
import com.nequi.franchise.service.BranchService;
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
@RequestMapping("/api/branches")
@RequiredArgsConstructor
@Tag(name = "Branches", description = "API para gestión de sucursales")
public class BranchController {

    private final BranchService branchService;

    @GetMapping
    @Operation(summary = "Obtener todas las sucursales", description = "Retorna una lista de todas las sucursales con sus productos")
    public ResponseEntity<List<BranchResponseDTO>> getAllBranches() {
        List<BranchResponseDTO> branches = branchService.findAll();
        return ResponseEntity.ok(branches);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener sucursal por ID", description = "Retorna una sucursal específica con sus productos")
    public ResponseEntity<BranchResponseDTO> getBranchById(@PathVariable Long id) {
        BranchResponseDTO branch = branchService.findById(id);
        return ResponseEntity.ok(branch);
    }

    @GetMapping("/franchise/{franchiseId}")
    @Operation(summary = "Obtener sucursales por franquicia", description = "Retorna todas las sucursales de una franquicia específica")
    public ResponseEntity<List<BranchResponseDTO>> getBranchesByFranchise(@PathVariable Long franchiseId) {
        List<BranchResponseDTO> branches = branchService.findByFranchiseId(franchiseId);
        return ResponseEntity.ok(branches);
    }

    @PostMapping
    @Operation(summary = "Crear nueva sucursal", description = "Crea una nueva sucursal en el sistema")
    public ResponseEntity<BranchResponseDTO> createBranch(@Valid @RequestBody BranchRequestDTO request) {
        BranchResponseDTO branch = branchService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(branch);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar sucursal", description = "Actualiza completamente una sucursal existente")
    public ResponseEntity<BranchResponseDTO> updateBranch(@PathVariable Long id, @Valid @RequestBody BranchRequestDTO request) {
        BranchResponseDTO branch = branchService.update(id, request);
        return ResponseEntity.ok(branch);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar sucursal", description = "Elimina una sucursal del sistema")
    public ResponseEntity<Void> deleteBranch(@PathVariable Long id) {
        branchService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/name")
    @Operation(summary = "Actualizar nombre de sucursal", description = "Actualiza únicamente el nombre de una sucursal")
    public ResponseEntity<BranchResponseDTO> updateBranchName(@PathVariable Long id, @Valid @RequestBody NameUpdateRequestDTO request) {
        log.info("Solicitud PATCH para actualizar nombre de sucursal ID: {} a: {}", id, request.getName());
        BranchResponseDTO branch = branchService.updateName(id, request);
        log.info("Nombre de sucursal actualizado exitosamente con ID: {}", id);
        return ResponseEntity.ok(branch);
    }
}
