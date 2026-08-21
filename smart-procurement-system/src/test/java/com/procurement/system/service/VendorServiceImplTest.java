package com.procurement.system.service;

import com.procurement.system.dto.PagedResponseDTO;
import com.procurement.system.dto.VendorRequestDTO;
import com.procurement.system.dto.VendorResponseDTO;
import com.procurement.system.entity.Vendor;
import com.procurement.system.entity.VendorStatus;
import com.procurement.system.exception.BusinessException;
import com.procurement.system.exception.DuplicateResourceException;
import com.procurement.system.exception.ResourceNotFoundException;
import com.procurement.system.repository.VendorRepository;
import com.procurement.system.service.impl.VendorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendorServiceImplTest {

    @Mock
    private VendorRepository vendorRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private VendorServiceImpl vendorService;

    private VendorRequestDTO sampleRequestDTO;
    private Vendor sampleVendor;
    private VendorResponseDTO sampleResponseDTO;

    @BeforeEach
    void setUp() {
        sampleRequestDTO = VendorRequestDTO.builder()
                .companyName("Acme Global Tech")
                .gstNumber("22AAAAA0000A1Z5")
                .category("IT Services")
                .contactPerson("Alice Smith")
                .email("alice@acmeglobal.com")
                .phone("+919876543210")
                .address("789 Silicon Valley, Bangalore")
                .build();

        sampleVendor = Vendor.builder()
                .id(1L)
                .companyName("Acme Global Tech")
                .gstNumber("22AAAAA0000A1Z5")
                .category("IT Services")
                .contactPerson("Alice Smith")
                .email("alice@acmeglobal.com")
                .phone("+919876543210")
                .address("789 Silicon Valley, Bangalore")
                .status(VendorStatus.PENDING)
                .rating(0.0)
                .registeredDate(LocalDate.now())
                .build();

        sampleResponseDTO = VendorResponseDTO.builder()
                .id(1L)
                .companyName("Acme Global Tech")
                .gstNumber("22AAAAA0000A1Z5")
                .category("IT Services")
                .contactPerson("Alice Smith")
                .email("alice@acmeglobal.com")
                .phone("+919876543210")
                .address("789 Silicon Valley, Bangalore")
                .status(VendorStatus.PENDING)
                .rating(0.0)
                .registeredDate(LocalDate.now())
                .build();
    }

    @Test
    @DisplayName("Should successfully register vendor with PENDING status")
    void registerVendor_Success() {
        when(vendorRepository.existsByGstNumber(sampleRequestDTO.getGstNumber())).thenReturn(false);
        when(vendorRepository.existsByEmail(sampleRequestDTO.getEmail())).thenReturn(false);
        when(modelMapper.map(sampleRequestDTO, Vendor.class)).thenReturn(sampleVendor);
        when(vendorRepository.save(any(Vendor.class))).thenReturn(sampleVendor);
        when(modelMapper.map(sampleVendor, VendorResponseDTO.class)).thenReturn(sampleResponseDTO);

        VendorResponseDTO result = vendorService.registerVendor(sampleRequestDTO);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(VendorStatus.PENDING, result.getStatus());
        verify(vendorRepository, times(1)).save(any(Vendor.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when GST number already exists")
    void registerVendor_DuplicateGst_ThrowsException() {
        when(vendorRepository.existsByGstNumber(sampleRequestDTO.getGstNumber())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> vendorService.registerVendor(sampleRequestDTO));
        verify(vendorRepository, never()).save(any(Vendor.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when Email already exists")
    void registerVendor_DuplicateEmail_ThrowsException() {
        when(vendorRepository.existsByGstNumber(sampleRequestDTO.getGstNumber())).thenReturn(false);
        when(vendorRepository.existsByEmail(sampleRequestDTO.getEmail())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> vendorService.registerVendor(sampleRequestDTO));
        verify(vendorRepository, never()).save(any(Vendor.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when GST number format is invalid")
    void registerVendor_InvalidGst_ThrowsException() {
        sampleRequestDTO.setGstNumber("INVALID_GST_123");

        assertThrows(BusinessException.class, () -> vendorService.registerVendor(sampleRequestDTO));
        verify(vendorRepository, never()).save(any(Vendor.class));
    }

    @Test
    @DisplayName("Should return vendor details when vendor ID exists")
    void getVendorById_Success() {
        when(vendorRepository.findById(1L)).thenReturn(Optional.of(sampleVendor));
        when(modelMapper.map(sampleVendor, VendorResponseDTO.class)).thenReturn(sampleResponseDTO);

        VendorResponseDTO result = vendorService.getVendorById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Acme Global Tech", result.getCompanyName());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when vendor ID does not exist")
    void getVendorById_NotFound_ThrowsException() {
        when(vendorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> vendorService.getVendorById(99L));
    }

    @Test
    @DisplayName("Should successfully update vendor status to APPROVED")
    void approveVendor_Success() {
        when(vendorRepository.findById(1L)).thenReturn(Optional.of(sampleVendor));
        when(vendorRepository.save(any(Vendor.class))).thenReturn(sampleVendor);
        
        sampleResponseDTO.setStatus(VendorStatus.APPROVED);
        when(modelMapper.map(any(Vendor.class), eq(VendorResponseDTO.class))).thenReturn(sampleResponseDTO);

        VendorResponseDTO result = vendorService.approveVendor(1L);

        assertNotNull(result);
        assertEquals(VendorStatus.APPROVED, result.getStatus());
        verify(vendorRepository, times(1)).save(sampleVendor);
    }

    @Test
    @DisplayName("Should successfully update vendor status to REJECTED")
    void rejectVendor_Success() {
        when(vendorRepository.findById(1L)).thenReturn(Optional.of(sampleVendor));
        when(vendorRepository.save(any(Vendor.class))).thenReturn(sampleVendor);

        sampleResponseDTO.setStatus(VendorStatus.REJECTED);
        when(modelMapper.map(any(Vendor.class), eq(VendorResponseDTO.class))).thenReturn(sampleResponseDTO);

        VendorResponseDTO result = vendorService.rejectVendor(1L);

        assertNotNull(result);
        assertEquals(VendorStatus.REJECTED, result.getStatus());
        verify(vendorRepository, times(1)).save(sampleVendor);
    }

    @Test
    @DisplayName("Should successfully update vendor status to BLACKLISTED")
    void blacklistVendor_Success() {
        when(vendorRepository.findById(1L)).thenReturn(Optional.of(sampleVendor));
        when(vendorRepository.save(any(Vendor.class))).thenReturn(sampleVendor);

        sampleResponseDTO.setStatus(VendorStatus.BLACKLISTED);
        when(modelMapper.map(any(Vendor.class), eq(VendorResponseDTO.class))).thenReturn(sampleResponseDTO);

        VendorResponseDTO result = vendorService.blacklistVendor(1L);

        assertNotNull(result);
        assertEquals(VendorStatus.BLACKLISTED, result.getStatus());
        verify(vendorRepository, times(1)).save(sampleVendor);
    }

    @Test
    @DisplayName("Should return paginated vendors list")
    void getAllVendors_Success() {
        Page<Vendor> page = new PageImpl<>(List.of(sampleVendor));
        Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());

        when(vendorRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(sampleVendor, VendorResponseDTO.class)).thenReturn(sampleResponseDTO);

        PagedResponseDTO<VendorResponseDTO> response = vendorService.getAllVendors(null, null, 0, 10, "id", "asc");

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals(0, response.getPageNo());
        assertEquals(1, response.getTotalElements());
    }

    @Test
    @DisplayName("Should successfully delete existing vendor by ID")
    void deleteVendor_Success() {
        when(vendorRepository.findById(1L)).thenReturn(Optional.of(sampleVendor));
        doNothing().when(vendorRepository).delete(sampleVendor);

        assertDoesNotThrow(() -> vendorService.deleteVendor(1L));
        verify(vendorRepository, times(1)).delete(sampleVendor);
    }
}
