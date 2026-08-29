package management.motel.repository;

import management.motel.entity.Consumption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConsumptionRepository extends JpaRepository<Consumption, Long> {
    Optional<Consumption> findByRentalId(Long rentalId);
}
