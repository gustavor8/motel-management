package management.motel.repository;

import management.motel.entity.Shift;
import management.motel.entity.ShiftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface ShiftRepository extends JpaRepository<Shift, Long>, JpaSpecificationExecutor<Shift> {
    Optional<Shift> findByStatus(ShiftStatus status);
    boolean existsByStatus(ShiftStatus status);
    Optional<Shift> findByStatus_CodeIgnoreCase(String statusCode);

    @Query("SELECT COUNT(s) FROM Shift s WHERE " +
           "(:startDate IS NULL OR s.startDateTime >= :startDate) " +
           "AND (:endDate IS NULL OR s.startDateTime <= :endDate)")
    long countShiftsInPeriod(@Param("startDate") LocalDateTime startDate,
                             @Param("endDate") LocalDateTime endDate);
}
