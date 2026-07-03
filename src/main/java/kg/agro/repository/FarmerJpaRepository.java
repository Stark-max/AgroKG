package kg.agro.repository;

import kg.agro.domain.FarmerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FarmerJpaRepository extends JpaRepository<FarmerEntity, Long> {
}
