package kg.agro.dto;

import java.time.LocalDate;

import kg.agro.domain.MarketListingDocument;

public record MarketListingDto(String id, Long farmerId, String product, String region, double quantityKg,
                               double priceKgs, String status, LocalDate createdAt) {
    public static MarketListingDto from(MarketListingDocument listing) {
        return new MarketListingDto(
                listing.getId(),
                listing.getFarmerId(),
                listing.getProduct(),
                listing.getRegion(),
                listing.getQuantityKg(),
                listing.getPriceKgs(),
                listing.getStatus(),
                listing.getCreatedAt()
        );
    }
}
