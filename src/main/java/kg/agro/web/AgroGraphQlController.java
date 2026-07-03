package kg.agro.web;

import java.util.List;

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
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class AgroGraphQlController {
    private final AgroService agroService;

    public AgroGraphQlController(AgroService agroService) {
        this.agroService = agroService;
    }

    @QueryMapping
    public SummaryDto summary() {
        return agroService.summary();
    }

    @QueryMapping
    public List<FarmerDto> farmers(@Argument String region, @Argument String q) {
        return agroService.farmers(region, q);
    }

    @QueryMapping
    public List<FieldPlotDto> fields(@Argument String region) {
        return agroService.fields(region);
    }

    @QueryMapping
    public List<MarketListingDto> listings(@Argument String region, @Argument String product,
                                           @Argument Double maxPrice) {
        return agroService.listings(region, product, maxPrice);
    }

    @QueryMapping
    public List<WeatherRecommendationDto> weatherRecommendations(@Argument String region) {
        return agroService.weatherRecommendations(region);
    }

    @MutationMapping
    public FarmerDto createFarmer(@Valid @Argument CreateFarmerRequest input) {
        return agroService.createFarmer(input);
    }

    @MutationMapping
    public FieldPlotDto createField(@Valid @Argument CreateFieldPlotRequest input) {
        return agroService.createField(input);
    }

    @MutationMapping
    public MarketListingDto createListing(@Valid @Argument CreateMarketListingRequest input) {
        return agroService.createListing(input);
    }
}
