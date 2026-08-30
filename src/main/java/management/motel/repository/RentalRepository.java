package management.motel.repository;

import management.motel.entity.Rental;
import management.motel.entity.RentalStatus;
import management.motel.entity.Shift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long>, JpaSpecificationExecutor<Rental> {
    List<Rental> findAllByStatus(RentalStatus status);
    List<Rental> findAllByShift(Shift shift);
    boolean existsBySuiteIdAndStatus(Long suiteId, RentalStatus status);

    long countByShiftAndStatus_CodeIgnoreCase(Shift shift, String statusCode);
    List<Rental> findAllByShiftAndStatus_CodeIgnoreCase(Shift shift, String statusCode);

    @Query("SELECT COALESCE(SUM(r.totalValue), 0) FROM Rental r WHERE (r.closingShift = :shift OR (r.closingShift IS NULL AND r.shift = :shift)) AND UPPER(r.status.code) = UPPER(:statusCode)")
    BigDecimal sumTotalValueByShiftAndStatusCode(@Param("shift") Shift shift, @Param("statusCode") String statusCode);

    @Query("SELECT r FROM Rental r WHERE UPPER(r.status.code) = UPPER(:statusCode) " +
           "AND (:startDate IS NULL OR r.endTime >= :startDate) " +
           "AND (:endDate IS NULL OR r.endTime <= :endDate)")
    List<Rental> findFinishedRentalsInPeriod(@Param("statusCode") String statusCode,
                                            @Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT r FROM Rental r WHERE UPPER(r.status.code) = UPPER(:statusCode) " +
           "AND (:startDate IS NULL OR r.startTime >= :startDate) " +
           "AND (:endDate IS NULL OR r.startTime <= :endDate)")
    List<Rental> findActiveRentalsInPeriod(@Param("statusCode") String statusCode,
                                           @Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(r) FROM Rental r WHERE " +
           "(:startDate IS NULL OR r.startTime >= :startDate) " +
           "AND (:endDate IS NULL OR r.startTime <= :endDate)")
    long countTotalRentalsInPeriod(@Param("startDate") LocalDateTime startDate,
                                   @Param("endDate") LocalDateTime endDate);
}
