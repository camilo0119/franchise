package com.nequi.franchise.service;

import com.nequi.franchise.dto.BranchRequestDTO;
import com.nequi.franchise.dto.BranchResponseDTO;
import com.nequi.franchise.dto.NameUpdateRequestDTO;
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
                .phoneNumber("1234567890")
                .franchise(franchise)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        requestDTO = BranchRequestDTO.builder()
                .name("Test Branch")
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

    @Test
    void updateName_ShouldUpdateBranchName_WhenValidRequest() {
        // Given
        Long branchId = 1L;
        Long franchiseId = 1L;
        String newName = "Nueva Sucursal";
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name(newName)
                .build();

        Franchise franchise = Franchise.builder()
                .id(franchiseId)
                .name("Test Franchise")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Branch existingBranch = Branch.builder()
                .id(branchId)
                .name("Sucursal Original")
                .address("Dirección original")
                .phoneNumber("123456789")
                .franchise(franchise)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Branch updatedBranch = Branch.builder()
                .id(branchId)
                .name(newName)
                .address("Dirección original")
                .phoneNumber("123456789")
                .franchise(franchise)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(branchRepository.findById(branchId)).thenReturn(Optional.of(existingBranch));
        when(branchRepository.existsByNameAndFranchiseId(newName, franchiseId)).thenReturn(false);
        when(branchRepository.save(any(Branch.class))).thenReturn(updatedBranch);

        // When
        BranchResponseDTO result = branchService.updateName(branchId, request);

        // Then
        assertNotNull(result);
        assertEquals(branchId, result.getId());
        assertEquals(newName, result.getName());
        assertEquals("Dirección original", result.getAddress());
        assertEquals("123456789", result.getPhoneNumber());
        assertEquals(franchiseId, result.getFranchiseId());

        verify(branchRepository).findById(branchId);
        verify(branchRepository).existsByNameAndFranchiseId(newName, franchiseId);
        verify(branchRepository).save(any(Branch.class));
    }

    @Test
    void updateName_ShouldThrowRuntimeException_WhenBranchNotFound() {
        // Given
        Long branchId = 1L;
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name("Nueva Sucursal")
                .build();

        when(branchRepository.findById(branchId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> branchService.updateName(branchId, request));
        verify(branchRepository).findById(branchId);
        verify(branchRepository, never()).existsByNameAndFranchiseId(anyString(), anyLong());
        verify(branchRepository, never()).save(any(Branch.class));
    }

    @Test
    void updateName_ShouldThrowRuntimeException_WhenNameAlreadyExistsInFranchise() {
        // Given
        Long branchId = 1L;
        Long franchiseId = 1L;
        String newName = "Sucursal Duplicada";
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name(newName)
                .build();

        Franchise franchise = Franchise.builder()
                .id(franchiseId)
                .name("Test Franchise")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Branch existingBranch = Branch.builder()
                .id(branchId)
                .name("Sucursal Original")
                .address("Dirección original")
                .phoneNumber("123456789")
                .franchise(franchise)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(branchRepository.findById(branchId)).thenReturn(Optional.of(existingBranch));
        when(branchRepository.existsByNameAndFranchiseId(newName, franchiseId)).thenReturn(true);

        // When & Then
        assertThrows(RuntimeException.class, () -> branchService.updateName(branchId, request));
        verify(branchRepository).findById(branchId);
        verify(branchRepository).existsByNameAndFranchiseId(newName, franchiseId);
        verify(branchRepository, never()).save(any(Branch.class));
    }

    @Test
    void updateName_ShouldAllowSameName_WhenUpdatingSameBranch() {
        // Given
        Long branchId = 1L;
        Long franchiseId = 1L;
        String sameName = "Sucursal Original";
        NameUpdateRequestDTO request = NameUpdateRequestDTO.builder()
                .name(sameName)
                .build();

        Franchise franchise = Franchise.builder()
                .id(franchiseId)
                .name("Test Franchise")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Branch existingBranch = Branch.builder()
                .id(branchId)
                .name(sameName)
                .address("Dirección original")
                .phoneNumber("123456789")
                .franchise(franchise)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(branchRepository.findById(branchId)).thenReturn(Optional.of(existingBranch));
        when(branchRepository.existsByNameAndFranchiseId(sameName, franchiseId)).thenReturn(true);
        when(branchRepository.save(any(Branch.class))).thenReturn(existingBranch);

        // When
        BranchResponseDTO result = branchService.updateName(branchId, request);

        // Then
        assertNotNull(result);
        assertEquals(branchId, result.getId());
        assertEquals(sameName, result.getName());

        verify(branchRepository).findById(branchId);
        verify(branchRepository).existsByNameAndFranchiseId(sameName, franchiseId);
        verify(branchRepository).save(any(Branch.class));
    }
}
