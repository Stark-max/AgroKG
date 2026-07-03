package kg.agro.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateFarmerRequest(
        @NotBlank String name,
        @NotBlank String region,
        @NotBlank String village,
        String phone,
        @NotBlank String focus,
        Boolean organic
) {
}
