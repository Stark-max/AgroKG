package kg.agro.dto;

import kg.agro.domain.WeatherRecommendationEntity;

public record WeatherRecommendationDto(Long id, String region, String severity, String title, String details,
                                       String action) {
    public static WeatherRecommendationDto from(WeatherRecommendationEntity recommendation) {
        return new WeatherRecommendationDto(
                recommendation.getId(),
                recommendation.getRegion(),
                recommendation.getSeverity(),
                recommendation.getTitle(),
                recommendation.getDetails(),
                recommendation.getAction()
        );
    }
}
