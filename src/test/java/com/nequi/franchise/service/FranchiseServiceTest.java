package com.nequi.franchise.service;

import com.nequi.franchise.dto.FranchiseRequestDTO;
import com.nequi.franchise.dto.FranchiseResponseDTO;
import com.nequi.franchise.model.Franchise;
import com.nequi.franchise.repository.FranchiseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FranchiseServiceTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private FranchiseService franchiseService;

    private Franchise franchise;
    private FranchiseRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        franchise = Franchise.builder()
                .id(1L)
                .name("Test Franchise")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        requestDTO = FranchiseRequestDTO.builder()
                .name("Test Franchise")
                .description("Test Description")
                .build();
    }

    @Test
    void findById_ShouldReturnFranchiseResponseDTO_WhenFranchiseExists() {
        when(franchiseRepository.findById(1L)).thenReturn(Optional.of(franchise));

        FranchiseResponseDTO result = franchiseService.findById(1L);

        assertNotNull(result);
        assertEquals("Test Franchise", result.getName());
        assertEquals("Test Description", result.getDescription());
        verify(franchiseRepository).findById(1L);
    }

    @Test
    void findById_ShouldThrowRuntimeException_WhenFranchiseNotFound() {
        when(franchiseRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> franchiseService.findById(1L));
        verify(franchiseRepository).findById(1L);
    }

    @Test
    void create_ShouldReturnFranchiseResponseDTO_WhenValidRequest() {
        when(franchiseRepository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(franchise);

        FranchiseResponseDTO result = franchiseService.create(requestDTO);

        assertNotNull(result);
        assertEquals("Test Franchise", result.getName());
        verify(franchiseRepository).existsByNameIgnoreCase("Test Franchise");
        verify(franchiseRepository).save(any(Franchise.class));
    }

    @Test
    void create_ShouldThrowRuntimeException_WhenFranchiseNameExists() {
        when(franchiseRepository.existsByNameIgnoreCase(anyString())).thenReturn(true);

        assertThrows(RuntimeException.class, () -> franchiseService.create(requestDTO));
        verify(franchiseRepository).existsByNameIgnoreCase("Test Franchise");
        verify(franchiseRepository, never()).save(any(Franchise.class));
    }

    @Test
    void update_ShouldReturnUpdatedFranchiseResponseDTO_WhenValidRequest() {
        when(franchiseRepository.findById(1L)).thenReturn(Optional.of(franchise));
        when(franchiseRepository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(franchise);

        FranchiseResponseDTO result = franchiseService.update(1L, requestDTO);

        assertNotNull(result);
        assertEquals("Test Franchise", result.getName());
        verify(franchiseRepository).findById(1L);
        verify(franchiseRepository).save(any(Franchise.class));
    }

    @Test
    void deleteById_ShouldDeleteFranchise_WhenFranchiseExists() {
        when(franchiseRepository.existsById(1L)).thenReturn(true);

        franchiseService.deleteById(1L);

        verify(franchiseRepository).existsById(1L);
        verify(franchiseRepository).deleteById(1L);
    }

    @Test
    void deleteById_ShouldThrowRuntimeException_WhenFranchiseNotFound() {
        when(franchiseRepository.existsById(1L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> franchiseService.deleteById(1L));
        verify(franchiseRepository).existsById(1L);
        verify(franchiseRepository, never()).deleteById(1L);
    }
}
