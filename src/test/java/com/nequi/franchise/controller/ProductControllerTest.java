package com.nequi.franchise.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nequi.franchise.dto.ProductRequestDTO;
import com.nequi.franchise.dto.ProductResponseDTO;
import com.nequi.franchise.dto.ProductStockResponseDTO;
import com.nequi.franchise.dto.StockUpdateRequestDTO;
import com.nequi.franchise.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductResponseDTO productResponseDTO;
    private ProductRequestDTO productRequestDTO;
    private StockUpdateRequestDTO stockUpdateDTO;
    private ProductStockResponseDTO productStockResponseDTO;

    @BeforeEach
    void setUp() {
        productResponseDTO = ProductResponseDTO.builder()
                .id(1L)
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("10.00"))
                .stock(100)
                .branchId(1L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        productRequestDTO = ProductRequestDTO.builder()
                .name("Test Product")
                .description("Test Description")
                .price(new BigDecimal("10.00"))
                .stock(100)
                .branchId(1L)
                .build();

        stockUpdateDTO = StockUpdateRequestDTO.builder()
                .stock(150)
                .build();

        productStockResponseDTO = ProductStockResponseDTO.builder()
                .productId(1L)
                .productName("Test Product")
                .stock(100)
                .branchId(1L)
                .branchName("Test Branch")
                .franchiseId(1L)
                .franchiseName("Test Franchise")
                .build();
    }

    @Test
    void getAllProducts_ShouldReturnListOfProducts() throws Exception {
        List<ProductResponseDTO> products = Arrays.asList(productResponseDTO);
        when(productService.findAll()).thenReturn(products);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Test Product"));
    }

    @Test
    void getProductById_ShouldReturnProduct_WhenProductExists() throws Exception {
        when(productService.findById(1L)).thenReturn(productResponseDTO);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    void getProductsByBranch_ShouldReturnListOfProducts() throws Exception {
        List<ProductResponseDTO> products = Arrays.asList(productResponseDTO);
        when(productService.findByBranchId(1L)).thenReturn(products);

        mockMvc.perform(get("/api/products/branch/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].branchId").value(1));
    }

    @Test
    void getProductsWithMaxStockByFranchise_ShouldReturnListOfProducts() throws Exception {
        List<ProductStockResponseDTO> products = Arrays.asList(productStockResponseDTO);
        when(productService.findProductsWithMaxStockByFranchise(1L)).thenReturn(products);

        mockMvc.perform(get("/api/products/franchise/1/max-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].productName").value("Test Product"));
    }

    @Test
    void createProduct_ShouldReturnCreatedProduct_WhenValidRequest() throws Exception {
        when(productService.create(any(ProductRequestDTO.class))).thenReturn(productResponseDTO);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    void updateProductStock_ShouldReturnUpdatedProduct_WhenValidRequest() throws Exception {
        when(productService.updateStock(anyLong(), any(StockUpdateRequestDTO.class))).thenReturn(productResponseDTO);

        mockMvc.perform(patch("/api/products/1/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(stockUpdateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    void deleteProduct_ShouldReturnNoContent_WhenProductExists() throws Exception {
        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());
    }
}
