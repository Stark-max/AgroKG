package kg.agro.repository;

import kg.agro.domain.WeatherRecommendationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeatherRecommendationJpaRepository extends JpaRepository<WeatherRecommendationEntity, Long> {
}
