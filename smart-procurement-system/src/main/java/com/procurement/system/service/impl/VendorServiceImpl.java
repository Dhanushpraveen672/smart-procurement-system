package com.procurement.system.service.impl;

import com.procurement.system.dto.PagedResponseDTO;
import com.procurement.system.dto.VendorRequestDTO;
import com.procurement.system.dto.VendorResponseDTO;
import com.procurement.system.entity.Vendor;
import com.procurement.system.entity.VendorStatus;
import com.procurement.system.exception.BusinessException;
import com.procurement.system.exception.DuplicateResourceException;
import com.procurement.system.exception.ResourceNotFoundException;
import com.procurement.system.repository.VendorRepository;
import com.procurement.system.service.VendorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class VendorServiceImpl implements VendorService {

    private static final String GST_REGEX = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$";
    private static final Pattern GST_PATTERN = Pattern.compile(GST_REGEX);

    private final VendorRepository vendorRepository;
    private final ModelMapper modelMapper;

    @Override
    public VendorResponseDTO registerVendor(VendorRequestDTO requestDTO) {
        log.info("Registering new vendor: {}", requestDTO.getCompanyName());

        validateGstFormat(requestDTO.getGstNumber());

        if (vendorRepository.existsByGstNumber(requestDTO.getGstNumber())) {
            throw new DuplicateResourceException("Vendor", "GST number", requestDTO.getGstNumber());
        }

        if (vendorRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException("Vendor", "email", requestDTO.getEmail());
        }

        Vendor vendor = modelMapper.map(requestDTO, Vendor.class);
        vendor.setStatus(VendorStatus.PENDING);
        vendor.setRating(0.0);
        vendor.setRegisteredDate(LocalDate.now());

        Vendor savedVendor = vendorRepository.save(vendor);
        log.info("Vendor registered successfully with ID: {}", savedVendor.getId());
        return modelMapper.map(savedVendor, VendorResponseDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<VendorResponseDTO> getAllVendors(
            VendorStatus status, String category, int pageNo, int pageSize, String sortBy, String sortDir) {
        log.info("Fetching vendors with status: {}, category: {}, pageNo: {}, pageSize: {}", status, category, pageNo, pageSize);

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Vendor> vendorPage;

        if (status != null && category != null && !category.trim().isEmpty()) {
            vendorPage = vendorRepository.findByStatusAndCategory(status, category, pageable);
        } else if (status != null) {
            vendorPage = vendorRepository.findByStatus(status, pageable);
        } else if (category != null && !category.trim().isEmpty()) {
            vendorPage = vendorRepository.findByCategory(category, pageable);
        } else {
            vendorPage = vendorRepository.findAll(pageable);
        }

        List<VendorResponseDTO> content = vendorPage.getContent()
                .stream()
                .map(vendor -> modelMapper.map(vendor, VendorResponseDTO.class))
                .collect(Collectors.toList());

        return PagedResponseDTO.<VendorResponseDTO>builder()
                .content(content)
                .pageNo(vendorPage.getNumber())
                .pageSize(vendorPage.getSize())
                .totalElements(vendorPage.getTotalElements())
                .totalPages(vendorPage.getTotalPages())
                .last(vendorPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public VendorResponseDTO getVendorById(Long id) {
        log.info("Fetching vendor by ID: {}", id);
        Vendor vendor = findVendorOrThrow(id);
        return modelMapper.map(vendor, VendorResponseDTO.class);
    }

    @Override
    public VendorResponseDTO updateVendor(Long id, VendorRequestDTO requestDTO) {
        log.info("Updating vendor with ID: {}", id);
        Vendor existingVendor = findVendorOrThrow(id);

        validateGstFormat(requestDTO.getGstNumber());

        if (!existingVendor.getGstNumber().equalsIgnoreCase(requestDTO.getGstNumber())
                && vendorRepository.existsByGstNumber(requestDTO.getGstNumber())) {
            throw new DuplicateResourceException("Vendor", "GST number", requestDTO.getGstNumber());
        }

        if (!existingVendor.getEmail().equalsIgnoreCase(requestDTO.getEmail())
                && vendorRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException("Vendor", "email", requestDTO.getEmail());
        }

        existingVendor.setCompanyName(requestDTO.getCompanyName());
        existingVendor.setGstNumber(requestDTO.getGstNumber());
        existingVendor.setCategory(requestDTO.getCategory());
        existingVendor.setContactPerson(requestDTO.getContactPerson());
        existingVendor.setEmail(requestDTO.getEmail());
        existingVendor.setPhone(requestDTO.getPhone());
        existingVendor.setAddress(requestDTO.getAddress());

        Vendor updatedVendor = vendorRepository.save(existingVendor);
        return modelMapper.map(updatedVendor, VendorResponseDTO.class);
    }

    @Override
    public VendorResponseDTO approveVendor(Long id) {
        log.info("Approving vendor ID: {}", id);
        Vendor vendor = findVendorOrThrow(id);
        vendor.setStatus(VendorStatus.APPROVED);
        return modelMapper.map(vendorRepository.save(vendor), VendorResponseDTO.class);
    }

    @Override
    public VendorResponseDTO rejectVendor(Long id) {
        log.info("Rejecting vendor ID: {}", id);
        Vendor vendor = findVendorOrThrow(id);
        vendor.setStatus(VendorStatus.REJECTED);
        return modelMapper.map(vendorRepository.save(vendor), VendorResponseDTO.class);
    }

    @Override
    public VendorResponseDTO blacklistVendor(Long id) {
        log.info("Blacklisting vendor ID: {}", id);
        Vendor vendor = findVendorOrThrow(id);
        vendor.setStatus(VendorStatus.BLACKLISTED);
        return modelMapper.map(vendorRepository.save(vendor), VendorResponseDTO.class);
    }

    @Override
    public void deleteVendor(Long id) {
        log.info("Deleting vendor ID: {}", id);
        Vendor vendor = findVendorOrThrow(id);
        vendorRepository.delete(vendor);
    }

    private Vendor findVendorOrThrow(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", "id", id));
    }

    private void validateGstFormat(String gstNumber) {
        if (gstNumber == null || !GST_PATTERN.matcher(gstNumber).matches()) {
            throw new BusinessException("Invalid GST number format: " + gstNumber + ". Format must match 22AAAAA0000A1Z5");
        }
    }
}
