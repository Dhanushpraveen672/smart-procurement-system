package com.procurement.system.dto;

import com.procurement.system.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User registration payload")
public class RegisterRequestDTO {

    @NotBlank(message = "Name is required")
    @Schema(description = "User full name", example = "Jane Manager")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    @Schema(description = "User email address", example = "jane.manager@company.com")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    @Schema(description = "User password", example = "SecretPass123!")
    private String password;

    @NotNull(message = "Role is required")
    @Schema(description = "Assigned user role (ADMIN, PROCUREMENT_OFFICER, APPROVER, VENDOR)", example = "PROCUREMENT_OFFICER")
    private Role role;
}
