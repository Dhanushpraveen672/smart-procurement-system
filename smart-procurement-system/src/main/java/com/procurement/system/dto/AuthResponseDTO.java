package com.procurement.system.dto;

import com.procurement.system.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "JWT authentication response payload")
public class AuthResponseDTO {

    @Schema(description = "Bearer JWT access token")
    private String accessToken;

    @Builder.Default
    @Schema(description = "Token authorization scheme", example = "Bearer")
    private String tokenType = "Bearer";

    @Schema(description = "User ID", example = "1")
    private Long userId;

    @Schema(description = "User name", example = "Jane Manager")
    private String name;

    @Schema(description = "User registered email", example = "jane.manager@company.com")
    private String email;

    @Schema(description = "User system role", example = "PROCUREMENT_OFFICER")
    private Role role;
}
