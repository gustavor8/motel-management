package management.motel.repository;

import management.motel.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long>, JpaSpecificationExecutor<StockMovement> {
    List<StockMovement> findAllByProductId(Long productId);
    List<StockMovement> findAllByDateTimeBetween(LocalDateTime start, LocalDateTime end);
}
