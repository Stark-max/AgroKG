package kg.agro.domain;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("market_listings")
public class MarketListingDocument {
    @Id
    private String id;

    private Long farmerId;
    private String product;
    private String region;
    private double quantityKg;
    private double priceKgs;
    private String status;
    private LocalDate createdAt;

    protected MarketListingDocument() {
    }

    public MarketListingDocument(Long farmerId, String product, String region, double quantityKg, double priceKgs,
                                 String status, LocalDate createdAt) {
        this.farmerId = farmerId;
        this.product = product;
        this.region = region;
        this.quantityKg = quantityKg;
        this.priceKgs = priceKgs;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public Long getFarmerId() {
        return farmerId;
    }

    public String getProduct() {
        return product;
    }

    public String getRegion() {
        return region;
    }

    public double getQuantityKg() {
        return quantityKg;
    }

    public double getPriceKgs() {
        return priceKgs;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }
}
