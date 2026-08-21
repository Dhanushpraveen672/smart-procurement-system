package com.procurement.system.dto;

import com.procurement.system.entity.VendorStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Vendor details response payload")
public class VendorResponseDTO {

    @Schema(description = "Unique vendor ID", example = "1")
    private Long id;

    @Schema(description = "Legal company name", example = "Acme Procurement Solutions Pvt Ltd")
    private String companyName;

    @Schema(description = "15-digit GST identification number", example = "22AAAAA0000A1Z5")
    private String gstNumber;

    @Schema(description = "Vendor business category", example = "IT Hardware & Equipment")
    private String category;

    @Schema(description = "Primary contact person", example = "John Doe")
    private String contactPerson;

    @Schema(description = "Primary business email address", example = "johndoe@acme.com")
    private String email;

    @Schema(description = "Contact phone number", example = "+919876543210")
    private String phone;

    @Schema(description = "Office/Registered address", example = "123 Tech Park, Industrial Area, Bangalore")
    private String address;

    @Schema(description = "Current vendor onboarding status", example = "PENDING")
    private VendorStatus status;

    @Schema(description = "Vendor rating score (0.0 to 5.0)", example = "4.5")
    private Double rating;

    @Schema(description = "Vendor registration date", example = "2026-08-21")
    private LocalDate registeredDate;

    @Schema(description = "Record creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Record last updated timestamp")
    private LocalDateTime updatedAt;
}
