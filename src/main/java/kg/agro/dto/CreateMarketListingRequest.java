package kg.agro.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateMarketListingRequest(
        @NotNull @Min(1) Long farmerId,
        @NotBlank String product,
        @NotNull @DecimalMin("0.0") Double quantityKg,
        @NotNull @DecimalMin("0.0") Double priceKgs,
        String status
) {
}
