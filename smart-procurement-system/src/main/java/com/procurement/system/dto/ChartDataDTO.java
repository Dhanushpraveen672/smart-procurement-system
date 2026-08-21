package com.procurement.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Generic analytics chart data payload ready for UI consumption")
public class ChartDataDTO {

    @Schema(description = "Chart title / header description", example = "Spend Analysis by Department")
    private String title;

    @Schema(description = "X-axis labels / Categories", example = "[\"Engineering\", \"Marketing\", \"Operations\"]")
    private List<String> labels;

    @Schema(description = "Y-axis numeric values corresponding to labels", example = "[50000.00, 25000.00, 75000.00]")
    private List<Number> values;

    @Schema(description = "Optional additional metric key-value pairs")
    private Map<String, Object> metadata;
}
