package com.nequi.franchise.service;

import com.nequi.franchise.dto.BranchRequestDTO;
import com.nequi.franchise.dto.BranchResponseDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
import com.nequi.franchise.dto.ProductResponseDTO;
import com.nequi.franchise.model.Branch;
import com.nequi.franchise.model.Franchise;
import com.nequi.franchise.model.Product;
import com.nequi.franchise.repository.BranchRepository;
import com.nequi.franchise.repository.FranchiseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BranchService {

    private final BranchRepository branchRepository;
    private final FranchiseRepository franchiseRepository;

    @Cacheable(value = "branches", key = "#id")
    @Transactional(readOnly = true)
    public BranchResponseDTO findById(Long id) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sucursal no encontrada con ID: " + id));
        return mapToResponseDTO(branch);
    }

    @Cacheable(value = "branches", key = "'franchise_' + #franchiseId")
    @Transactional(readOnly = true)
    public List<BranchResponseDTO> findByFranchiseId(Long franchiseId) {
        return branchRepository.findByFranchiseId(franchiseId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "branches", key = "'all'")
    @Transactional(readOnly = true)
    public List<BranchResponseDTO> findAll() {
        return branchRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @CacheEvict(value = "branches", allEntries = true)
    public BranchResponseDTO create(BranchRequestDTO request) {
        log.info("Creando nueva sucursal: {} para franquicia ID: {}", request.getName(), request.getFranchiseId());
        
        Franchise franchise = franchiseRepository.findById(request.getFranchiseId())
                .orElseThrow(() -> {
                    log.error("Franquicia no encontrada con ID: {} para crear sucursal", request.getFranchiseId());
                    return new RuntimeException("Franquicia no encontrada con ID: " + request.getFranchiseId());
                });

        if (branchRepository.existsByNameAndFranchiseId(request.getName(), request.getFranchiseId())) {
            log.error("Intento de crear sucursal con nombre duplicado: {} en franquicia ID: {}", 
                     request.getName(), request.getFranchiseId());
            throw new RuntimeException("Ya existe una sucursal con el nombre: " + request.getName() + " en esta franquicia");
        }

        Branch branch = Branch.builder()
                .name(request.getName())
                .address(request.getAddress())
                .phoneNumber(request.getPhoneNumber())
                .franchise(franchise)
                .build();

        branch = branchRepository.save(branch);
        franchise.addBranch(branch);
        log.info("Sucursal creada exitosamente: {} (ID: {}) para franquicia: {}", 
                branch.getName(), branch.getId(), franchise.getName());
        return mapToResponseDTO(branch);
    }

    @CachePut(value = "branches", key = "#id")
    @CacheEvict(value = "branches", key = "'all'")
    public BranchResponseDTO update(Long id, BranchRequestDTO request) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sucursal no encontrada con ID: " + id));

        Franchise franchise = franchiseRepository.findById(request.getFranchiseId())
                .orElseThrow(() -> new RuntimeException("Franquicia no encontrada con ID: " + request.getFranchiseId()));

        if (branchRepository.existsByNameAndFranchiseId(request.getName(), request.getFranchiseId()) && 
            !branch.getName().equals(request.getName())) {
            throw new RuntimeException("Ya existe una sucursal con el nombre: " + request.getName() + " en esta franquicia");
        }

        branch.setName(request.getName());
        branch.setAddress(request.getAddress());
        branch.setPhoneNumber(request.getPhoneNumber());
        branch.setFranchise(franchise);

        branch = branchRepository.save(branch);
        return mapToResponseDTO(branch);
    }

    @CacheEvict(value = "branches", allEntries = true)
    public void deleteById(Long id) {
        if (!branchRepository.existsById(id)) {
            throw new RuntimeException("Sucursal no encontrada con ID: " + id);
        }
        branchRepository.deleteById(id);
    }

    @CachePut(value = "branches", key = "#id")
    @CacheEvict(value = "branches", key = "'all'")
    public BranchResponseDTO updateName(Long id, NameUpdateRequestDTO request) {
        log.info("Actualizando nombre de sucursal con ID: {} a: {}", id, request.getName());
        
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Intento de actualizar nombre de sucursal inexistente con ID: {}", id);
                    return new RuntimeException("Sucursal no encontrada con ID: " + id);
                });

        if (branchRepository.existsByNameAndFranchiseId(request.getName(), branch.getFranchise().getId()) && 
            !branch.getName().equals(request.getName())) {
            log.error("Intento de actualizar sucursal con nombre duplicado: {} en franquicia ID: {}", 
                     request.getName(), branch.getFranchise().getId());
            throw new RuntimeException("Ya existe una sucursal con el nombre: " + request.getName() + " en esta franquicia");
        }

        String oldName = branch.getName();
        branch.setName(request.getName());

        branch = branchRepository.save(branch);
        log.info("Nombre de sucursal actualizado exitosamente: {} -> {} (ID: {})", oldName, branch.getName(), id);
        return mapToResponseDTO(branch);
    }

    private BranchResponseDTO mapToResponseDTO(Branch branch) {
        return BranchResponseDTO.builder()
                .id(branch.getId())
                .name(branch.getName())
                .address(branch.getAddress())
                .phoneNumber(branch.getPhoneNumber())
                .createdAt(branch.getCreatedAt())
                .updatedAt(branch.getUpdatedAt())
                .franchiseId(branch.getFranchise().getId())
                .products(branch.getProducts() != null ?
                    branch.getProducts().stream()
                        .map(this::mapProductToResponseDTO)
                        .collect(Collectors.toList()) : null)
                .build();
    }

    private ProductResponseDTO mapProductToResponseDTO(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .branchId(product.getBranch().getId())
                .build();
    }
}
