package com.nequi.franchise.service;

import com.nequi.franchise.dto.ProductRequestDTO;
import com.nequi.franchise.dto.ProductResponseDTO;
import com.nequi.franchise.dto.StockUpdateRequestDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
import com.nequi.franchise.model.Branch;
import com.nequi.franchise.model.Franchise;
import com.nequi.franchise.model.Product;
import com.nequi.franchise.repository.BranchRepository;
import com.nequi.franchise.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;
    private Branch branch;
    private Franchise franchise;
    private ProductRequestDTO requestDTO;
    private StockUpdateRequestDTO stockUpdateDTO;

    @BeforeEach
    void setUp() {
        franchise = Franchise.builder()
                .id(1L)
                .name("Test Franchise")
                .build();

        branch = Branch.builder()
                .id(1L)
                .name("Test Branch")
                .franchise(franchise)
                .build();

        product = Product.builder()
                .id(1L)
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("10.00"))
                .stock(100)
                .branch(branch)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        requestDTO = ProductRequestDTO.builder()
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("10.00"))
                .stock(100)
                .branchId(1L)
                .build();

        stockUpdateDTO = StockUpdateRequestDTO.builder()
                .stock(150)
                .build();
    }

    @Test
    void findById_ShouldReturnProductResponseDTO_WhenProductExists() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductResponseDTO result = productService.findById(1L);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        assertEquals(new BigDecimal("10.00"), result.getPrice());
        assertEquals(100, result.getStock());
        verify(productRepository).findById(1L);
    }

    @Test
    void findById_ShouldThrowRuntimeException_WhenProductNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productService.findById(1L));
        verify(productRepository).findById(1L);
    }

    @Test
    void create_ShouldReturnProductResponseDTO_WhenValidRequest() {
        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));
        when(productRepository.existsByNameAndBranchId(anyString(), anyLong())).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductResponseDTO result = productService.create(requestDTO);

        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        verify(branchRepository).findById(1L);
        verify(productRepository).existsByNameAndBranchId("Test Product", 1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void create_ShouldThrowRuntimeException_WhenBranchNotFound() {
        when(branchRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productService.create(requestDTO));
        verify(branchRepository).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateStock_ShouldReturnUpdatedProductResponseDTO_WhenValidRequest() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductResponseDTO result = productService.updateStock(1L, stockUpdateDTO);

        assertNotNull(result);
        assertEquals(150, result.getStock());
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void updateStock_ShouldThrowRuntimeException_WhenProductNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productService.updateStock(1L, stockUpdateDTO));
        verify(productRepository).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void deleteById_ShouldDeleteProduct_WhenProductExists() {
        when(productRepository.existsById(1L)).thenReturn(true);

        productService.deleteById(1L);

        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    void updateName_ShouldUpdateProductName_WhenValidRequest() {
        // Given
        Long productId = 1L;
        Long branchId = 1L;
        String newName = "Nuevo Producto";
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name(newName)
                .build();

        Franchise franchise = Franchise.builder()
                .id(1L)
                .name("Test Franchise")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Branch branch = Branch.builder()
                .id(branchId)
                .name("Test Branch")
                .phoneNumber("123456789")
                .franchise(franchise)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Product existingProduct = Product.builder()
                .id(productId)
                .name("Producto Original")
                .description("Descripción original")
                .price(new BigDecimal("100.00"))
                .stock(50)
                .branch(branch)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Product updatedProduct = Product.builder()
                .id(productId)
                .name(newName)
                .description("Descripción original")
                .price(new BigDecimal("100.00"))
                .stock(50)
                .branch(branch)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
        when(productRepository.existsByNameAndBranchId(newName, branchId)).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        // When
        ProductResponseDTO result = productService.updateName(productId, request);

        // Then
        assertNotNull(result);
        assertEquals(productId, result.getId());
        assertEquals(newName, result.getName());
        assertEquals("Descripción original", result.getDescription());
        assertEquals(new BigDecimal("100.00"), result.getPrice());
        assertEquals(50, result.getStock());
        assertEquals(branchId, result.getBranchId());

        verify(productRepository).findById(productId);
        verify(productRepository).existsByNameAndBranchId(newName, branchId);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void updateName_ShouldThrowRuntimeException_WhenProductNotFound() {
        // Given
        Long productId = 1L;
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name("Nuevo Producto")
                .build();

        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> productService.updateName(productId, request));
        verify(productRepository).findById(productId);
        verify(productRepository, never()).existsByNameAndBranchId(anyString(), anyLong());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateName_ShouldThrowRuntimeException_WhenNameAlreadyExistsInBranch() {
        // Given
        Long productId = 1L;
        Long branchId = 1L;
        String newName = "Producto Duplicado";
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name(newName)
                .build();

        Franchise franchise = Franchise.builder()
                .id(1L)
                .name("Test Franchise")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Branch branch = Branch.builder()
                .id(branchId)
                .name("Test Branch")
                .phoneNumber("123456789")
                .franchise(franchise)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Product existingProduct = Product.builder()
                .id(productId)
                .name("Producto Original")
                .description("Descripción original")
                .price(new BigDecimal("100.00"))
                .stock(50)
                .branch(branch)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
        when(productRepository.existsByNameAndBranchId(newName, branchId)).thenReturn(true);

        // When & Then
        assertThrows(RuntimeException.class, () -> productService.updateName(productId, request));
        verify(productRepository).findById(productId);
        verify(productRepository).existsByNameAndBranchId(newName, branchId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateName_ShouldAllowSameName_WhenUpdatingSameProduct() {
        // Given
        Long productId = 1L;
        Long branchId = 1L;
        String sameName = "Producto Original";
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name(sameName)
                .build();

        Franchise franchise = Franchise.builder()
                .id(1L)
                .name("Test Franchise")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Branch branch = Branch.builder()
                .id(branchId)
                .name("Test Branch")
                .phoneNumber("123456789")
                .franchise(franchise)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Product existingProduct = Product.builder()
                .id(productId)
                .name(sameName)
                .description("Descripción original")
                .price(new BigDecimal("100.00"))
                .stock(50)
                .branch(branch)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
        when(productRepository.existsByNameAndBranchId(sameName, branchId)).thenReturn(true);
        when(productRepository.save(any(Product.class))).thenReturn(existingProduct);

        // When
        ProductResponseDTO result = productService.updateName(productId, request);

        // Then
        assertNotNull(result);
        assertEquals(productId, result.getId());
        assertEquals(sameName, result.getName());

        verify(productRepository).findById(productId);
        verify(productRepository).existsByNameAndBranchId(sameName, branchId);
        verify(productRepository).save(any(Product.class));
    }
}
