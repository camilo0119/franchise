package com.nequi.franchise.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nequi.franchise.dto.BranchRequestDTO;
import com.nequi.franchise.dto.BranchResponseDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
import com.nequi.franchise.service.BranchService;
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

@WebMvcTest(BranchController.class)
class BranchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BranchService branchService;

    @Autowired
    private ObjectMapper objectMapper;

    private BranchResponseDTO branchResponseDTO;
    private BranchRequestDTO branchRequestDTO;

    @BeforeEach
    void setUp() {
        branchResponseDTO = BranchResponseDTO.builder()
                .id(1L)
                .name("Test Branch")
                .address("Test Address")
                .phoneNumber("1234567890")
                .franchiseId(1L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        branchRequestDTO = BranchRequestDTO.builder()
                .name("Test Branch")
                .address("Test Address")
                .phoneNumber("1234567890")
                .franchiseId(1L)
                .build();
    }

    @Test
    void getAllBranches_ShouldReturnListOfBranches() throws Exception {
        List<BranchResponseDTO> branches = Arrays.asList(branchResponseDTO);
        when(branchService.findAll()).thenReturn(branches);

        mockMvc.perform(get("/api/branches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Test Branch"));
    }

    @Test
    void getBranchById_ShouldReturnBranch_WhenBranchExists() throws Exception {
        when(branchService.findById(1L)).thenReturn(branchResponseDTO);

        mockMvc.perform(get("/api/branches/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Branch"));
    }

    @Test
    void getBranchesByFranchise_ShouldReturnListOfBranches() throws Exception {
        List<BranchResponseDTO> branches = Arrays.asList(branchResponseDTO);
        when(branchService.findByFranchiseId(1L)).thenReturn(branches);

        mockMvc.perform(get("/api/branches/franchise/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].franchiseId").value(1));
    }

    @Test
    void createBranch_ShouldReturnCreatedBranch_WhenValidRequest() throws Exception {
        when(branchService.create(any(BranchRequestDTO.class))).thenReturn(branchResponseDTO);

        mockMvc.perform(post("/api/branches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(branchRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Branch"));
    }

    @Test
    void updateBranch_ShouldReturnUpdatedBranch_WhenValidRequest() throws Exception {
        when(branchService.update(anyLong(), any(BranchRequestDTO.class))).thenReturn(branchResponseDTO);

        mockMvc.perform(put("/api/branches/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(branchRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Branch"));
    }

    @Test
    void deleteBranch_ShouldReturnNoContent_WhenBranchExists() throws Exception {
        mockMvc.perform(delete("/api/branches/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void updateBranchName_ShouldReturnUpdatedBranch_WhenValidRequest() throws Exception {
        // Given
        Long branchId = 1L;
        String newName = "Sucursal Actualizada";
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name(newName)
                .build();

        BranchResponseDTO response = BranchResponseDTO.builder()
                .id(branchId)
                .name(newName)
                .address("Test Address")
                .phoneNumber("123456789")
                .franchiseId(1L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(branchService.updateName(branchId, request)).thenReturn(response);

        // When & Then
        mockMvc.perform(patch("/api/branches/{id}/name", branchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(branchId))
                .andExpect(jsonPath("$.name").value(newName))
                .andExpect(jsonPath("$.address").value("Test Address"))
                .andExpect(jsonPath("$.phoneNumber").value("123456789"))
                .andExpect(jsonPath("$.franchiseId").value(1L));
    }

    @Test
    void updateBranchName_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Given
        Long branchId = 1L;
        NameUpdateRequestDTO invalidRequest = NameUpdateRequestDTO.builder()
                .name("") // Invalid: empty name
                .build();

        // When & Then
        mockMvc.perform(patch("/api/branches/{id}/name", branchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateBranchName_ShouldReturnBadRequest_WhenNameTooLong() throws Exception {
        // Given
        Long branchId = 1L;
        String longName = "A".repeat(101); // Invalid: name too long
        NameUpdateRequestDTO invalidRequest = NameUpdateRequestDTO.builder()
                .name(longName)
                .build();

        // When & Then
        mockMvc.perform(patch("/api/branches/{id}/name", branchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
