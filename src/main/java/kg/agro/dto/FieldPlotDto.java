package kg.agro.dto;

import kg.agro.domain.FieldPlotEntity;

public record FieldPlotDto(Long id, Long farmerId, String farmer, String region, String name, double areaHa,
                           String soilType, String crop, String irrigation, String harvestHistory) {
    public static FieldPlotDto from(FieldPlotEntity field) {
        return new FieldPlotDto(
                field.getId(),
                field.getFarmer().getId(),
                field.getFarmer().getName(),
                field.getFarmer().getRegion(),
                field.getName(),
                field.getAreaHa(),
                field.getSoilType(),
                field.getCrop(),
                field.getIrrigation(),
                field.getHarvestHistory()
        );
    }
}
