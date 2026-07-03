package kg.agro.service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import kg.agro.domain.FarmerEntity;
import kg.agro.domain.FieldPlotEntity;
import kg.agro.domain.MarketListingDocument;
import kg.agro.dto.CreateFarmerRequest;
import kg.agro.dto.CreateFieldPlotRequest;
import kg.agro.dto.CreateMarketListingRequest;
import kg.agro.dto.FarmerDto;
import kg.agro.dto.FieldPlotDto;
import kg.agro.dto.MarketListingDto;
import kg.agro.dto.SummaryDto;
import kg.agro.dto.WeatherRecommendationDto;
import kg.agro.events.AgroEventPublisher;
import kg.agro.repository.FarmerJpaRepository;
import kg.agro.repository.FieldPlotJpaRepository;
import kg.agro.repository.MarketListingMongoRepository;
import kg.agro.repository.WeatherRecommendationJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AgroService {
    private static final Logger log = LoggerFactory.getLogger(AgroService.class);
    private static final String SUMMARY_CACHE_KEY = "agrokg:summary:v1";

    private final FarmerJpaRepository farmerRepository;
    private final FieldPlotJpaRepository fieldPlotRepository;
    private final MarketListingMongoRepository marketListingRepository;
    private final WeatherRecommendationJpaRepository weatherRecommendationRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final AgroEventPublisher eventPublisher;

    public AgroService(FarmerJpaRepository farmerRepository, FieldPlotJpaRepository fieldPlotRepository,
                       MarketListingMongoRepository marketListingRepository,
                       WeatherRecommendationJpaRepository weatherRecommendationRepository,
                       StringRedisTemplate redisTemplate, ObjectMapper objectMapper,
                       AgroEventPublisher eventPublisher) {
        this.farmerRepository = farmerRepository;
        this.fieldPlotRepository = fieldPlotRepository;
        this.marketListingRepository = marketListingRepository;
        this.weatherRecommendationRepository = weatherRecommendationRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public SummaryDto summary() {
        SummaryDto cached = readSummaryCache();
        if (cached != null) {
            return cached;
        }

        List<MarketListingDto> preview = marketListingRepository.findAll().stream()
                .sorted(Comparator.comparing(MarketListingDocument::getPriceKgs))
                .limit(4)
                .map(MarketListingDto::from)
                .toList();

        SummaryDto summary = new SummaryDto(
                farmerRepository.count(),
                fieldPlotRepository.count(),
                round(fieldPlotRepository.findAll().stream().mapToDouble(FieldPlotEntity::getAreaHa).sum()),
                marketListingRepository.findAll().stream()
                        .filter(listing -> "ACTIVE".equalsIgnoreCase(listing.getStatus()))
                        .count(),
                weatherRecommendationRepository.count(),
                preview
        );
        writeSummaryCache(summary);
        return summary;
    }

    @Transactional(readOnly = true)
    public List<FarmerDto> farmers(String region, String q) {
        return farmerRepository.findAll(Sort.by("name")).stream()
                .filter(farmer -> matches(farmer.getRegion(), region))
                .filter(farmer -> contains(farmer.getName(), q)
                        || contains(farmer.getFocus(), q)
                        || contains(farmer.getVillage(), q))
                .map(FarmerDto::from)
                .toList();
    }

    @Transactional
    public FarmerDto createFarmer(CreateFarmerRequest request) {
        FarmerEntity farmer = farmerRepository.save(new FarmerEntity(
                request.name().trim(),
                request.region().trim(),
                request.village().trim(),
                normalize(request.phone()),
                request.focus().trim(),
                Boolean.TRUE.equals(request.organic())
        ));
        invalidateSummaryCache();
        FarmerDto dto = FarmerDto.from(farmer);
        eventPublisher.publish("farmer.created", dto);
        return dto;
    }

    @Transactional(readOnly = true)
    public List<FieldPlotDto> fields(String region) {
        return fieldPlotRepository.findAll(Sort.by("crop", "name")).stream()
                .filter(field -> matches(field.getFarmer().getRegion(), region))
                .map(FieldPlotDto::from)
                .toList();
    }

    @Transactional
    public FieldPlotDto createField(CreateFieldPlotRequest request) {
        FarmerEntity farmer = farmerRepository.findById(request.farmerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Farmer not found: " + request.farmerId()));
        FieldPlotEntity field = fieldPlotRepository.save(new FieldPlotEntity(
                farmer,
                request.name().trim(),
                round(request.areaHa()),
                request.soilType().trim(),
                request.crop().trim(),
                normalize(request.irrigation()),
                normalizeWithDefault(request.harvestHistory(), "Нет истории")
        ));
        invalidateSummaryCache();
        FieldPlotDto dto = FieldPlotDto.from(field);
        eventPublisher.publish("field.created", dto);
        return dto;
    }

    @Transactional(readOnly = true)
    public List<MarketListingDto> listings(String region, String product, Double maxPrice) {
        double ceiling = maxPrice == null ? Double.MAX_VALUE : maxPrice;
        return marketListingRepository.findAll().stream()
                .filter(listing -> matches(listing.getRegion(), region))
                .filter(listing -> contains(listing.getProduct(), product))
                .filter(listing -> listing.getPriceKgs() <= ceiling)
                .sorted(Comparator.comparing(MarketListingDocument::getRegion)
                        .thenComparing(MarketListingDocument::getProduct))
                .map(MarketListingDto::from)
                .toList();
    }

    @Transactional
    public MarketListingDto createListing(CreateMarketListingRequest request) {
        FarmerEntity farmer = farmerRepository.findById(request.farmerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Farmer not found: " + request.farmerId()));
        MarketListingDocument listing = marketListingRepository.save(new MarketListingDocument(
                farmer.getId(),
                request.product().trim(),
                farmer.getRegion(),
                round(request.quantityKg()),
                round(request.priceKgs()),
                normalizeWithDefault(request.status(), "ACTIVE").toUpperCase(Locale.ROOT),
                LocalDate.now()
        ));
        invalidateSummaryCache();
        MarketListingDto dto = MarketListingDto.from(listing);
        eventPublisher.publish("market.listing.created", dto);
        return dto;
    }

    @Transactional(readOnly = true)
    public List<WeatherRecommendationDto> weatherRecommendations(String region) {
        return weatherRecommendationRepository.findAll(Sort.by(Sort.Direction.DESC, "severity")).stream()
                .filter(item -> matches(item.getRegion(), region))
                .map(WeatherRecommendationDto::from)
                .toList();
    }

    private SummaryDto readSummaryCache() {
        try {
            String json = redisTemplate.opsForValue().get(SUMMARY_CACHE_KEY);
            if (json == null || json.isBlank()) {
                return null;
            }
            return objectMapper.readValue(json, SummaryDto.class);
        } catch (RuntimeException | JsonProcessingException ex) {
            log.warn("Redis summary cache read failed", ex);
            return null;
        }
    }

    private void writeSummaryCache(SummaryDto summary) {
        try {
            redisTemplate.opsForValue().set(SUMMARY_CACHE_KEY, objectMapper.writeValueAsString(summary),
                    Duration.ofSeconds(30));
        } catch (RuntimeException | JsonProcessingException ex) {
            log.warn("Redis summary cache write failed", ex);
        }
    }

    private void invalidateSummaryCache() {
        try {
            redisTemplate.delete(SUMMARY_CACHE_KEY);
        } catch (RuntimeException ex) {
            log.warn("Redis summary cache invalidation failed", ex);
        }
    }

    private boolean matches(String value, String filter) {
        return filter == null || filter.isBlank() || value.equalsIgnoreCase(filter);
    }

    private boolean contains(String value, String filter) {
        return filter == null || filter.isBlank()
                || value.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeWithDefault(String value, String fallback) {
        String normalized = normalize(value);
        return normalized.isBlank() ? fallback : normalized;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
