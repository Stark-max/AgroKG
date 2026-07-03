package kg.agro.repository;

import kg.agro.domain.MarketListingDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MarketListingMongoRepository extends MongoRepository<MarketListingDocument, String> {
}
