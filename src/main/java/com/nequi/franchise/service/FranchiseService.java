package com.nequi.franchise.service;

import com.nequi.franchise.dto.BranchResponseDTO;
import com.nequi.franchise.dto.FranchiseRequestDTO;
import com.nequi.franchise.dto.FranchiseResponseDTO;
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
public class FranchiseService {

    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;

    @Cacheable(value = "franchises", key = "#id")
    @Transactional(readOnly = true)
    public FranchiseResponseDTO findById(Long id) {
        log.debug("Buscando franquicia con ID: {}", id);
        Franchise franchise = franchiseRepository.findByIdWithBranches(id)
                .orElseThrow(() -> {
                    log.error("Franquicia no encontrada con ID: {}", id);
                    return new RuntimeException("Franquicia no encontrada con ID: " + id);
                });
        log.info("Franquicia encontrada: {} (ID: {})", franchise.getName(), id);
        return mapToResponseDTO(franchise);
    }

    @Cacheable(value = "franchises", key = "'all'")
    @Transactional(readOnly = true)
    public List<FranchiseResponseDTO> findAll() {
        log.debug("Obteniendo todas las franquicias");
        List<Franchise> franchises = franchiseRepository.findAllWithBranches();
        log.info("Se encontraron {} franquicias", franchises.size());
        return franchises.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @CacheEvict(value = "franchises", allEntries = true)
    public FranchiseResponseDTO create(FranchiseRequestDTO request) {
        log.info("Creando nueva franquicia: {}", request.getName());
        
        if (franchiseRepository.existsByNameIgnoreCase(request.getName())) {
            log.error("Intento de crear franquicia con nombre duplicado: {}", request.getName());
            throw new RuntimeException("Ya existe una franquicia con el nombre: " + request.getName());
        }

        Franchise franchise = Franchise.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        franchise = franchiseRepository.save(franchise);
        log.info("Franquicia creada exitosamente: {} (ID: {})", franchise.getName(), franchise.getId());
        return mapToResponseDTO(franchise);
    }

    @CachePut(value = "franchises", key = "#id")
    @CacheEvict(value = "franchises", key = "'all'")
    public FranchiseResponseDTO update(Long id, FranchiseRequestDTO request) {
        log.info("Actualizando franquicia con ID: {} a nombre: {}", id, request.getName());
        
        Franchise franchise = franchiseRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Intento de actualizar franquicia inexistente con ID: {}", id);
                    return new RuntimeException("Franquicia no encontrada con ID: " + id);
                });

        if (franchiseRepository.existsByNameIgnoreCase(request.getName()) && 
            !franchise.getName().equals(request.getName())) {
            log.error("Intento de actualizar franquicia con nombre duplicado: {}", request.getName());
            throw new RuntimeException("Ya existe una franquicia con el nombre: " + request.getName());
        }

        String oldName = franchise.getName();
        franchise.setName(request.getName());
        franchise.setDescription(request.getDescription());

        franchise = franchiseRepository.save(franchise);
        log.info("Franquicia actualizada exitosamente: {} -> {} (ID: {})", oldName, franchise.getName(), id);
        return mapToResponseDTO(franchise);
    }

    @CacheEvict(value = "franchises", allEntries = true)
    public void deleteById(Long id) {
        log.info("Eliminando franquicia con ID: {}", id);
        
        if (!franchiseRepository.existsById(id)) {
            log.error("Intento de eliminar franquicia inexistente con ID: {}", id);
            throw new RuntimeException("Franquicia no encontrada con ID: " + id);
        }
        
        franchiseRepository.deleteById(id);
        log.info("Franquicia eliminada exitosamente con ID: {}", id);
    }

    @CachePut(value = "franchises", key = "#id")
    @CacheEvict(value = "franchises", key = "'all'")
    public FranchiseResponseDTO updateName(Long id, NameUpdateRequestDTO request) {
        log.info("Actualizando nombre de franquicia con ID: {} a: {}", id, request.getName());
        
        Franchise franchise = franchiseRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Intento de actualizar nombre de franquicia inexistente con ID: {}", id);
                    return new RuntimeException("Franquicia no encontrada con ID: " + id);
                });

        if (franchiseRepository.existsByNameIgnoreCase(request.getName()) && 
            !franchise.getName().equals(request.getName())) {
            log.error("Intento de actualizar franquicia con nombre duplicado: {}", request.getName());
            throw new RuntimeException("Ya existe una franquicia con el nombre: " + request.getName());
        }

        String oldName = franchise.getName();
        franchise.setName(request.getName());

        franchise = franchiseRepository.save(franchise);
        log.info("Nombre de franquicia actualizado exitosamente: {} -> {} (ID: {})", oldName, franchise.getName(), id);
        return mapToResponseDTO(franchise);
    }

    private FranchiseResponseDTO mapToResponseDTO(Franchise franchise) {
        return FranchiseResponseDTO.builder()
                .id(franchise.getId())
                .name(franchise.getName())
                .description(franchise.getDescription())
                .createdAt(franchise.getCreatedAt())
                .updatedAt(franchise.getUpdatedAt())
                .branches(franchise.getBranches() != null ? 
                    franchise.getBranches().stream()
                        .map(this::mapBranchToResponseDTO)
                        .toList() : null)
                .build();
    }

    private BranchResponseDTO mapBranchToResponseDTO(Branch branch) {
        // Cargar los productos de la branch
        Branch branchWithProducts = branchRepository.findById(branch.getId())
                .orElse(branch);
        
        return BranchResponseDTO.builder()
                .id(branchWithProducts.getId())
                .name(branchWithProducts.getName())
                .address(branchWithProducts.getAddress())
                .phoneNumber(branchWithProducts.getPhoneNumber())
                .franchiseId(branchWithProducts.getFranchise().getId())
                .createdAt(branchWithProducts.getCreatedAt())
                .updatedAt(branchWithProducts.getUpdatedAt())
                .products(branchWithProducts.getProducts() != null ?
                    branchWithProducts.getProducts().stream()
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
