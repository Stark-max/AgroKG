package kg.agro.repository;

import kg.agro.domain.FieldPlotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FieldPlotJpaRepository extends JpaRepository<FieldPlotEntity, Long> {
}
