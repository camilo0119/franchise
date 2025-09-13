package com.nequi.franchise.service;

import com.nequi.franchise.dto.BranchRequestDTO;
import com.nequi.franchise.dto.BranchResponseDTO;
import com.nequi.franchise.model.Branch;
import com.nequi.franchise.model.Franchise;
import com.nequi.franchise.repository.BranchRepository;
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
class BranchServiceTest {

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private BranchService branchService;

    private Branch branch;
    private Franchise franchise;
    private BranchRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        franchise = Franchise.builder()
                .id(1L)
                .name("Test Franchise")
                .build();

        branch = Branch.builder()
                .id(1L)
                .name("Test Branch")
                .address("Test Address")
                .phoneNumber("1234567890")
                .franchise(franchise)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        requestDTO = BranchRequestDTO.builder()
                .name("Test Branch")
                .address("Test Address")
                .phoneNumber("1234567890")
                .franchiseId(1L)
                .build();
    }

    @Test
    void findById_ShouldReturnBranchResponseDTO_WhenBranchExists() {
        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));

        BranchResponseDTO result = branchService.findById(1L);

        assertNotNull(result);
        assertEquals("Test Branch", result.getName());
        assertEquals("Test Address", result.getAddress());
        verify(branchRepository).findById(1L);
    }

    @Test
    void findById_ShouldThrowRuntimeException_WhenBranchNotFound() {
        when(branchRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> branchService.findById(1L));
        verify(branchRepository).findById(1L);
    }

    @Test
    void create_ShouldReturnBranchResponseDTO_WhenValidRequest() {
        when(franchiseRepository.findById(1L)).thenReturn(Optional.of(franchise));
        when(branchRepository.existsByNameAndFranchiseId(anyString(), anyLong())).thenReturn(false);
        when(branchRepository.save(any(Branch.class))).thenReturn(branch);

        BranchResponseDTO result = branchService.create(requestDTO);

        assertNotNull(result);
        assertEquals("Test Branch", result.getName());
        verify(franchiseRepository).findById(1L);
        verify(branchRepository).existsByNameAndFranchiseId("Test Branch", 1L);
        verify(branchRepository).save(any(Branch.class));
    }

    @Test
    void create_ShouldThrowRuntimeException_WhenFranchiseNotFound() {
        when(franchiseRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> branchService.create(requestDTO));
        verify(franchiseRepository).findById(1L);
        verify(branchRepository, never()).save(any(Branch.class));
    }

    @Test
    void create_ShouldThrowRuntimeException_WhenBranchNameExists() {
        when(franchiseRepository.findById(1L)).thenReturn(Optional.of(franchise));
        when(branchRepository.existsByNameAndFranchiseId(anyString(), anyLong())).thenReturn(true);

        assertThrows(RuntimeException.class, () -> branchService.create(requestDTO));
        verify(branchRepository).existsByNameAndFranchiseId("Test Branch", 1L);
        verify(branchRepository, never()).save(any(Branch.class));
    }

    @Test
    void update_ShouldReturnUpdatedBranchResponseDTO_WhenValidRequest() {
        when(branchRepository.findById(1L)).thenReturn(Optional.of(branch));
        when(franchiseRepository.findById(1L)).thenReturn(Optional.of(franchise));
        when(branchRepository.existsByNameAndFranchiseId(anyString(), anyLong())).thenReturn(false);
        when(branchRepository.save(any(Branch.class))).thenReturn(branch);

        BranchResponseDTO result = branchService.update(1L, requestDTO);

        assertNotNull(result);
        assertEquals("Test Branch", result.getName());
        verify(branchRepository).findById(1L);
        verify(franchiseRepository).findById(1L);
        verify(branchRepository).save(any(Branch.class));
    }

    @Test
    void deleteById_ShouldDeleteBranch_WhenBranchExists() {
        when(branchRepository.existsById(1L)).thenReturn(true);

        branchService.deleteById(1L);

        verify(branchRepository).existsById(1L);
        verify(branchRepository).deleteById(1L);
    }
}
