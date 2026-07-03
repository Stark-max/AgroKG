package kg.agro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "weather_recommendations")
public class WeatherRecommendationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String region;

    @Column(nullable = false)
    private String severity;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String details;

    @Column(nullable = false)
    private String action;

    protected WeatherRecommendationEntity() {
    }

    public WeatherRecommendationEntity(String region, String severity, String title, String details, String action) {
        this.region = region;
        this.severity = severity;
        this.title = title;
        this.details = details;
        this.action = action;
    }

    public Long getId() {
        return id;
    }

    public String getRegion() {
        return region;
    }

    public String getSeverity() {
        return severity;
    }

    public String getTitle() {
        return title;
    }

    public String getDetails() {
        return details;
    }

    public String getAction() {
        return action;
    }
}
