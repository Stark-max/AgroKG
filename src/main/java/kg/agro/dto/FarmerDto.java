package kg.agro.dto;

import kg.agro.domain.FarmerEntity;

public record FarmerDto(Long id, String name, String region, String village, String phone, String focus,
                        boolean organic) {
    public static FarmerDto from(FarmerEntity farmer) {
        return new FarmerDto(
                farmer.getId(),
                farmer.getName(),
                farmer.getRegion(),
                farmer.getVillage(),
                farmer.getPhone(),
                farmer.getFocus(),
                farmer.isOrganic()
        );
    }
}
