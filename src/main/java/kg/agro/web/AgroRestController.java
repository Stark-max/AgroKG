package kg.agro.web;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import kg.agro.dto.CreateFarmerRequest;
import kg.agro.dto.CreateFieldPlotRequest;
import kg.agro.dto.CreateMarketListingRequest;
import kg.agro.dto.FarmerDto;
import kg.agro.dto.FieldPlotDto;
import kg.agro.dto.MarketListingDto;
import kg.agro.dto.SummaryDto;
import kg.agro.dto.WeatherRecommendationDto;
import kg.agro.service.AgroService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AgroRestController {
    private final AgroService agroService;

    public AgroRestController(AgroService agroService) {
        this.agroService = agroService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "agrokg");
    }

    @GetMapping("/summary")
    public SummaryDto summary() {
        return agroService.summary();
    }

    @GetMapping("/farmers")
    public List<FarmerDto> farmers(@RequestParam(required = false) String region,
                                   @RequestParam(required = false) String q) {
        return agroService.farmers(region, q);
    }

    @PostMapping("/farmers")
    @ResponseStatus(HttpStatus.CREATED)
    public FarmerDto createFarmer(@Valid @RequestBody CreateFarmerRequest request) {
        return agroService.createFarmer(request);
    }

    @GetMapping("/fields")
    public List<FieldPlotDto> fields(@RequestParam(required = false) String region) {
        return agroService.fields(region);
    }

    @PostMapping("/fields")
    @ResponseStatus(HttpStatus.CREATED)
    public FieldPlotDto createField(@Valid @RequestBody CreateFieldPlotRequest request) {
        return agroService.createField(request);
    }

    @GetMapping("/listings")
    public List<MarketListingDto> listings(@RequestParam(required = false) String region,
                                           @RequestParam(required = false) String product,
                                           @RequestParam(required = false) Double maxPrice) {
        return agroService.listings(region, product, maxPrice);
    }

    @PostMapping("/listings")
    @ResponseStatus(HttpStatus.CREATED)
    public MarketListingDto createListing(@Valid @RequestBody CreateMarketListingRequest request) {
        return agroService.createListing(request);
    }

    @GetMapping("/weather/recommendations")
    public List<WeatherRecommendationDto> weatherRecommendations(@RequestParam(required = false) String region) {
        return agroService.weatherRecommendations(region);
    }
}
