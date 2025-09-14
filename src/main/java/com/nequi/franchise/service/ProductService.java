package com.nequi.franchise.service;

import com.nequi.franchise.dto.ProductRequestDTO;
import com.nequi.franchise.dto.ProductResponseDTO;
import com.nequi.franchise.dto.ProductStockResponseDTO;
import com.nequi.franchise.dto.StockUpdateRequestDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
import com.nequi.franchise.model.Branch;
import com.nequi.franchise.model.Product;
import com.nequi.franchise.repository.BranchRepository;
import com.nequi.franchise.repository.ProductRepository;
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
public class ProductService {

    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    @Cacheable(value = "products", key = "#id")
    @Transactional(readOnly = true)
    public ProductResponseDTO findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
        return mapToResponseDTO(product);
    }

    @Cacheable(value = "products", key = "'branch_' + #branchId")
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findByBranchId(Long branchId) {
        return productRepository.findByBranchId(branchId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "products", key = "'all'")
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findAll() {
        return productRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @CacheEvict(value = "products", allEntries = true)
    public ProductResponseDTO create(ProductRequestDTO request) {
        log.info("Creando nuevo producto: {} para sucursal ID: {}", request.getName(), request.getBranchId());
        
        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> {
                    log.error("Sucursal no encontrada con ID: {} para crear producto", request.getBranchId());
                    return new RuntimeException("Sucursal no encontrada con ID: " + request.getBranchId());
                });

        if (productRepository.existsByNameAndBranchId(request.getName(), request.getBranchId())) {
            log.error("Intento de crear producto con nombre duplicado: {} en sucursal ID: {}", 
                     request.getName(), request.getBranchId());
            throw new RuntimeException("Ya existe un producto con el nombre: " + request.getName() + " en esta sucursal");
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .branch(branch)
                .build();

        product = productRepository.save(product);
        branch.addProduct(product);
        log.info("Producto creado exitosamente: {} (ID: {}) en sucursal: {} con stock: {}", 
                product.getName(), product.getId(), branch.getName(), product.getStock());
        return mapToResponseDTO(product);
    }

    @CachePut(value = "products", key = "#id")
    @CacheEvict(value = "products", key = "'all'")
    public ProductResponseDTO update(Long id, ProductRequestDTO request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));

        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new RuntimeException("Sucursal no encontrada con ID: " + request.getBranchId()));

        if (productRepository.existsByNameAndBranchId(request.getName(), request.getBranchId()) && 
            !product.getName().equals(request.getName())) {
            throw new RuntimeException("Ya existe un producto con el nombre: " + request.getName() + " en esta sucursal");
        }

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setBranch(branch);

        product = productRepository.save(product);
        return mapToResponseDTO(product);
    }

    @CacheEvict(value = "products", allEntries = true)
    public void deleteById(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Producto no encontrado con ID: " + id);
        }
        productRepository.deleteById(id);
    }

    @CachePut(value = "products", key = "#id")
    @CacheEvict(value = "products", key = "'all'")
    public ProductResponseDTO updateStock(Long id, StockUpdateRequestDTO request) {
        log.info("Actualizando stock del producto ID: {} a cantidad: {}", id, request.getStock());
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Producto no encontrado con ID: {} para actualizar stock", id);
                    return new RuntimeException("Producto no encontrado con ID: " + id);
                });

        Integer oldStock = product.getStock();
        product.setStock(request.getStock());
        product = productRepository.save(product);
        
        log.info("Stock actualizado exitosamente para producto: {} (ID: {}) de {} a {}", 
                product.getName(), id, oldStock, product.getStock());
        return mapToResponseDTO(product);
    }

    @Cacheable(value = "products", key = "'maxStock_' + #franchiseId")
    @Transactional(readOnly = true)
    public List<ProductStockResponseDTO> findProductsWithMaxStockByFranchise(Long franchiseId) {
        log.debug("Buscando productos con máximo stock para franquicia ID: {}", franchiseId);
        List<Product> products = productRepository.findProductWithMaxStockByBranchForFranchise(franchiseId);
        log.info("Se encontraron {} productos con máximo stock para franquicia ID: {}", products.size(), franchiseId);
        return products.stream()
                .map(this::mapToProductStockResponseDTO)
                .collect(Collectors.toList());
    }

    private ProductResponseDTO mapToResponseDTO(Product product) {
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

    @CachePut(value = "products", key = "#id")
    @CacheEvict(value = "products", key = "'all'")
    public ProductResponseDTO updateName(Long id, NameUpdateRequestDTO request) {
        log.info("Actualizando nombre de producto con ID: {} a: {}", id, request.getName());
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Intento de actualizar nombre de producto inexistente con ID: {}", id);
                    return new RuntimeException("Producto no encontrado con ID: " + id);
                });

        if (productRepository.existsByNameAndBranchId(request.getName(), product.getBranch().getId()) && 
            !product.getName().equals(request.getName())) {
            log.error("Intento de actualizar producto con nombre duplicado: {} en sucursal ID: {}", 
                     request.getName(), product.getBranch().getId());
            throw new RuntimeException("Ya existe un producto con el nombre: " + request.getName() + " en esta sucursal");
        }

        String oldName = product.getName();
        product.setName(request.getName());

        product = productRepository.save(product);
        log.info("Nombre de producto actualizado exitosamente: {} -> {} (ID: {})", oldName, product.getName(), id);
        return mapToResponseDTO(product);
    }

    private ProductStockResponseDTO mapToProductStockResponseDTO(Product product) {
        return ProductStockResponseDTO.builder()
                .productId(product.getId())
                .productName(product.getName())
                .stock(product.getStock())
                .branchId(product.getBranch().getId())
                .branchName(product.getBranch().getName())
                .franchiseId(product.getBranch().getFranchise().getId())
                .franchiseName(product.getBranch().getFranchise().getName())
                .build();
    }
}
