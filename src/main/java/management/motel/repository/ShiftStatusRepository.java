package management.motel.repository;

import management.motel.entity.ShiftStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShiftStatusRepository extends JpaRepository<ShiftStatus, Long> {
    Optional<ShiftStatus> findByCode(String code);
}
