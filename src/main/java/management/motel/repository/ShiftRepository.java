package management.motel.repository;

import management.motel.entity.Shift;
import management.motel.entity.ShiftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ShiftRepository extends JpaRepository<Shift, Long>, JpaSpecificationExecutor<Shift> {
    Optional<Shift> findByStatus(ShiftStatus status);
    boolean existsByStatus(ShiftStatus status);
    Optional<Shift> findByStatus_CodeIgnoreCase(String statusCode);
}
