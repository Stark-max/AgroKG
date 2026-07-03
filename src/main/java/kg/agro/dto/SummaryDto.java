package kg.agro.dto;

import java.util.List;

public record SummaryDto(long farmers, long fields, double hectares, long activeListings, long alerts,
                         List<MarketListingDto> marketPreview) {
}
