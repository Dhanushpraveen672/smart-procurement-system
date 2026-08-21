package com.procurement.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Generic paginated response structure")
public class PagedResponseDTO<T> {

    @Schema(description = "List of items for the current page")
    private List<T> content;

    @Schema(description = "Zero-indexed current page number", example = "0")
    private int pageNo;

    @Schema(description = "Page size (number of items per page)", example = "10")
    private int pageSize;

    @Schema(description = "Total number of elements across all pages", example = "50")
    private long totalElements;

    @Schema(description = "Total number of pages", example = "5")
    private int totalPages;

    @Schema(description = "Flag indicating if this is the last page", example = "false")
    private boolean last;
}
