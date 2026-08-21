package com.procurement.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Vendor registration / update request payload")
public class VendorRequestDTO {

    @NotBlank(message = "Company name is required")
    @Schema(description = "Legal company name", example = "Acme Procurement Solutions Pvt Ltd")
    private String companyName;

    @NotBlank(message = "GST number is required")
    @Pattern(
            regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$",
            message = "Invalid GST number format. Standard format: 22AAAAA0000A1Z5"
    )
    @Schema(description = "15-digit GST identification number", example = "22AAAAA0000A1Z5")
    private String gstNumber;

    @NotBlank(message = "Category is required")
    @Schema(description = "Vendor business category", example = "IT Hardware & Equipment")
    private String category;

    @NotBlank(message = "Contact person name is required")
    @Schema(description = "Primary contact person", example = "John Doe")
    private String contactPerson;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Schema(description = "Primary business email address", example = "johndoe@acme.com")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[+]*[(]?[0-9]{1,4}[)]?[-\\s./0-9]*$", message = "Invalid phone number format")
    @Schema(description = "Contact phone number", example = "+919876543210")
    private String phone;

    @NotBlank(message = "Address is required")
    @Schema(description = "Office/Registered address", example = "123 Tech Park, Industrial Area, Bangalore")
    private String address;
}
