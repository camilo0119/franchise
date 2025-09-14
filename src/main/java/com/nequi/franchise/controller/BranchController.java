package com.nequi.franchise.controller;

import com.nequi.franchise.dto.BranchRequestDTO;
import com.nequi.franchise.dto.BranchResponseDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
import com.nequi.franchise.service.BranchService;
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
public class BranchController {

    private final BranchService branchService;

    @GetMapping
    public ResponseEntity<List<BranchResponseDTO>> getAllBranches() {
        List<BranchResponseDTO> branches = branchService.findAll();
        return ResponseEntity.ok(branches);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BranchResponseDTO> getBranchById(@PathVariable Long id) {
        BranchResponseDTO branch = branchService.findById(id);
        return ResponseEntity.ok(branch);
    }

    @GetMapping("/franchise/{franchiseId}")
    public ResponseEntity<List<BranchResponseDTO>> getBranchesByFranchise(@PathVariable Long franchiseId) {
        List<BranchResponseDTO> branches = branchService.findByFranchiseId(franchiseId);
        return ResponseEntity.ok(branches);
    }

    @PostMapping
    public ResponseEntity<BranchResponseDTO> createBranch(@Valid @RequestBody BranchRequestDTO request) {
        BranchResponseDTO branch = branchService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(branch);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BranchResponseDTO> updateBranch(@PathVariable Long id, @Valid @RequestBody BranchRequestDTO request) {
        BranchResponseDTO branch = branchService.update(id, request);
        return ResponseEntity.ok(branch);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBranch(@PathVariable Long id) {
        branchService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/name")
    public ResponseEntity<BranchResponseDTO> updateBranchName(@PathVariable Long id, @Valid @RequestBody NameUpdateRequestDTO request) {
        log.info("Solicitud PATCH para actualizar nombre de sucursal ID: {} a: {}", id, request.getName());
        BranchResponseDTO branch = branchService.updateName(id, request);
        log.info("Nombre de sucursal actualizado exitosamente con ID: {}", id);
        return ResponseEntity.ok(branch);
    }
}
