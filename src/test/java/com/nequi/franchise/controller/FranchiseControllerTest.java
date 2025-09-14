package com.nequi.franchise.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nequi.franchise.dto.FranchiseRequestDTO;
import com.nequi.franchise.dto.FranchiseResponseDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
import com.nequi.franchise.service.FranchiseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FranchiseController.class)
class FranchiseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FranchiseService franchiseService;

    @Autowired
    private ObjectMapper objectMapper;

    private FranchiseResponseDTO franchiseResponseDTO;
    private FranchiseRequestDTO franchiseRequestDTO;

    @BeforeEach
    void setUp() {
        franchiseResponseDTO = FranchiseResponseDTO.builder()
                .id(1L)
                .name("Test Franchise")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        franchiseRequestDTO = FranchiseRequestDTO.builder()
                .name("Test Franchise")
                .description("Test Description")
                .build();
    }

    @Test
    void getAllFranchises_ShouldReturnListOfFranchises() throws Exception {
        List<FranchiseResponseDTO> franchises = Arrays.asList(franchiseResponseDTO);
        when(franchiseService.findAll()).thenReturn(franchises);

        mockMvc.perform(get("/api/franchises"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Test Franchise"));
    }

    @Test
    void getFranchiseById_ShouldReturnFranchise_WhenFranchiseExists() throws Exception {
        when(franchiseService.findById(1L)).thenReturn(franchiseResponseDTO);

        mockMvc.perform(get("/api/franchises/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Franchise"));
    }

    @Test
    void createFranchise_ShouldReturnCreatedFranchise_WhenValidRequest() throws Exception {
        when(franchiseService.create(any(FranchiseRequestDTO.class))).thenReturn(franchiseResponseDTO);

        mockMvc.perform(post("/api/franchises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(franchiseRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Franchise"));
    }

    @Test
    void updateFranchise_ShouldReturnUpdatedFranchise_WhenValidRequest() throws Exception {
        when(franchiseService.update(anyLong(), any(FranchiseRequestDTO.class))).thenReturn(franchiseResponseDTO);

        mockMvc.perform(put("/api/franchises/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(franchiseRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Franchise"));
    }

    @Test
    void deleteFranchise_ShouldReturnNoContent_WhenFranchiseExists() throws Exception {
        mockMvc.perform(delete("/api/franchises/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void createFranchise_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        FranchiseRequestDTO invalidRequest = new FranchiseRequestDTO();
        invalidRequest.setName("");

        mockMvc.perform(post("/api/franchises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateFranchiseName_ShouldReturnUpdatedFranchise_WhenValidRequest() throws Exception {
        // Given
        Long franchiseId = 1L;
        String newName = "Franquicia Actualizada";
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name(newName)
                .build();

        FranchiseResponseDTO response = FranchiseResponseDTO.builder()
                .id(franchiseId)
                .name(newName)
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(franchiseService.updateName(franchiseId, request)).thenReturn(response);

        // When & Then
        mockMvc.perform(patch("/api/franchises/{id}/name", franchiseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(franchiseId))
                .andExpect(jsonPath("$.name").value(newName))
                .andExpect(jsonPath("$.description").value("Test Description"));
    }

    @Test
    void updateFranchiseName_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Given
        Long franchiseId = 1L;
        NameUpdateRequestDTO invalidRequest = NameUpdateRequestDTO.builder()
                .name("") // Invalid: empty name
                .build();

        // When & Then
        mockMvc.perform(patch("/api/franchises/{id}/name", franchiseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateFranchiseName_ShouldReturnBadRequest_WhenNameTooLong() throws Exception {
        // Given
        Long franchiseId = 1L;
        String longName = "A".repeat(101); // Invalid: name too long
        NameUpdateRequestDTO invalidRequest = NameUpdateRequestDTO.builder()
                .name(longName)
                .build();

        // When & Then
        mockMvc.perform(patch("/api/franchises/{id}/name", franchiseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
