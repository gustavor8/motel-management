package management.motel.repository;

import management.motel.entity.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RentalStatusRepository extends JpaRepository<RentalStatus, Long> {
    Optional<RentalStatus> findByCode(String code);
}
