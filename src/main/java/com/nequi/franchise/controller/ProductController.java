package com.nequi.franchise.controller;

import com.nequi.franchise.dto.ProductRequestDTO;
import com.nequi.franchise.dto.ProductResponseDTO;
import com.nequi.franchise.dto.ProductStockResponseDTO;
import com.nequi.franchise.dto.StockUpdateRequestDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
import com.nequi.franchise.service.ProductService;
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
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "API para gestión de productos")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "Obtener todos los productos", description = "Retorna una lista de todos los productos")
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {
        List<ProductResponseDTO> products = productService.findAll();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID", description = "Retorna un producto específico")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long id) {
        ProductResponseDTO product = productService.findById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/branch/{branchId}")
    @Operation(summary = "Obtener productos por sucursal", description = "Retorna todos los productos de una sucursal específica")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByBranch(@PathVariable Long branchId) {
        List<ProductResponseDTO> products = productService.findByBranchId(branchId);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/franchise/{franchiseId}/max-stock")
    @Operation(summary = "Obtener productos con máximo stock por franquicia", description = "Retorna los productos con mayor stock de una franquicia específica")
    public ResponseEntity<List<ProductStockResponseDTO>> getProductsWithMaxStockByFranchise(@PathVariable Long franchiseId) {
        log.info("Solicitud GET para obtener productos con máximo stock de franquicia ID: {}", franchiseId);
        List<ProductStockResponseDTO> products = productService.findProductsWithMaxStockByFranchise(franchiseId);
        log.debug("Retornando {} productos con máximo stock para franquicia ID: {}", products.size(), franchiseId);
        return ResponseEntity.ok(products);
    }

    @PostMapping
    @Operation(summary = "Crear nuevo producto", description = "Crea un nuevo producto en el sistema")
    public ResponseEntity<ProductResponseDTO> createProduct(@Valid @RequestBody ProductRequestDTO request) {
        ProductResponseDTO product = productService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto", description = "Actualiza completamente un producto existente")
    public ResponseEntity<ProductResponseDTO> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequestDTO request) {
        ProductResponseDTO product = productService.update(id, request);
        return ResponseEntity.ok(product);
    }

    @PatchMapping("/{id}/stock")
    @Operation(summary = "Actualizar stock de producto", description = "Actualiza únicamente el stock de un producto")
    public ResponseEntity<ProductResponseDTO> updateProductStock(@PathVariable Long id, @Valid @RequestBody StockUpdateRequestDTO request) {
        log.info("Solicitud PATCH para actualizar stock del producto ID: {} a cantidad: {}", id, request.getStock());
        ProductResponseDTO product = productService.updateStock(id, request);
        log.info("Stock actualizado exitosamente para producto ID: {}", id);
        return ResponseEntity.ok(product);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", description = "Elimina un producto del sistema")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/name")
    @Operation(summary = "Actualizar nombre de producto", description = "Actualiza únicamente el nombre de un producto")
    public ResponseEntity<ProductResponseDTO> updateProductName(@PathVariable Long id, @Valid @RequestBody NameUpdateRequestDTO request) {
        log.info("Solicitud PATCH para actualizar nombre de producto ID: {} a: {}", id, request.getName());
        ProductResponseDTO product = productService.updateName(id, request);
        log.info("Nombre de producto actualizado exitosamente con ID: {}", id);
        return ResponseEntity.ok(product);
    }
}
