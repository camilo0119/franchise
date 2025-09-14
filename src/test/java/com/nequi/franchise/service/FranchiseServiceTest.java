package com.nequi.franchise.service;

import com.nequi.franchise.dto.FranchiseRequestDTO;
import com.nequi.franchise.dto.FranchiseResponseDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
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

    @Test
    void updateName_ShouldUpdateFranchiseName_WhenValidRequest() {
        // Given
        Long franchiseId = 1L;
        String newName = "Nueva Franquicia";
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name(newName)
                .build();

        Franchise existingFranchise = Franchise.builder()
                .id(franchiseId)
                .name("Franquicia Original")
                .description("Descripción original")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Franchise updatedFranchise = Franchise.builder()
                .id(franchiseId)
                .name(newName)
                .description("Descripción original")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Optional.of(existingFranchise));
        when(franchiseRepository.existsByNameIgnoreCase(newName)).thenReturn(false);
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(updatedFranchise);

        // When
        FranchiseResponseDTO result = franchiseService.updateName(franchiseId, request);

        // Then
        assertNotNull(result);
        assertEquals(franchiseId, result.getId());
        assertEquals(newName, result.getName());
        assertEquals("Descripción original", result.getDescription());

        verify(franchiseRepository).findById(franchiseId);
        verify(franchiseRepository).existsByNameIgnoreCase(newName);
        verify(franchiseRepository).save(any(Franchise.class));
    }

    @Test
    void updateName_ShouldThrowRuntimeException_WhenFranchiseNotFound() {
        // Given
        Long franchiseId = 1L;
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name("Nueva Franquicia")
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> franchiseService.updateName(franchiseId, request));
        verify(franchiseRepository).findById(franchiseId);
        verify(franchiseRepository, never()).existsByNameIgnoreCase(anyString());
        verify(franchiseRepository, never()).save(any(Franchise.class));
    }

    @Test
    void updateName_ShouldThrowRuntimeException_WhenNameAlreadyExists() {
        // Given
        Long franchiseId = 1L;
        String newName = "Franquicia Duplicada";
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name(newName)
                .build();

        Franchise existingFranchise = Franchise.builder()
                .id(franchiseId)
                .name("Franquicia Original")
                .description("Descripción original")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Optional.of(existingFranchise));
        when(franchiseRepository.existsByNameIgnoreCase(newName)).thenReturn(true);

        // When & Then
        assertThrows(RuntimeException.class, () -> franchiseService.updateName(franchiseId, request));
        verify(franchiseRepository).findById(franchiseId);
        verify(franchiseRepository).existsByNameIgnoreCase(newName);
        verify(franchiseRepository, never()).save(any(Franchise.class));
    }

    @Test
    void updateName_ShouldAllowSameName_WhenUpdatingSameFranchise() {
        // Given
        Long franchiseId = 1L;
        String sameName = "Franquicia Original";
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name(sameName)
                .build();

        Franchise existingFranchise = Franchise.builder()
                .id(franchiseId)
                .name(sameName)
                .description("Descripción original")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(franchiseRepository.findById(franchiseId)).thenReturn(Optional.of(existingFranchise));
        when(franchiseRepository.existsByNameIgnoreCase(sameName)).thenReturn(true);
        when(franchiseRepository.save(any(Franchise.class))).thenReturn(existingFranchise);

        // When
        FranchiseResponseDTO result = franchiseService.updateName(franchiseId, request);

        // Then
        assertNotNull(result);
        assertEquals(franchiseId, result.getId());
        assertEquals(sameName, result.getName());

        verify(franchiseRepository).findById(franchiseId);
        verify(franchiseRepository).existsByNameIgnoreCase(sameName);
        verify(franchiseRepository).save(any(Franchise.class));
    }
}
