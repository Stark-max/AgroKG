package kg.agro.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateFieldPlotRequest(
        @NotNull @Min(1) Long farmerId,
        @NotBlank String name,
        @NotNull @DecimalMin("0.0") Double areaHa,
        @NotBlank String soilType,
        @NotBlank String crop,
        String irrigation,
        String harvestHistory
) {
}
