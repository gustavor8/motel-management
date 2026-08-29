package management.motel.repository;

import management.motel.entity.Rental;
import management.motel.entity.RentalStatus;
import management.motel.entity.Shift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long>, JpaSpecificationExecutor<Rental> {
    List<Rental> findAllByStatus(RentalStatus status);
    List<Rental> findAllByShift(Shift shift);
    boolean existsBySuiteIdAndStatus(Long suiteId, RentalStatus status);

    long countByShiftAndStatus_CodeIgnoreCase(Shift shift, String statusCode);
    List<Rental> findAllByShiftAndStatus_CodeIgnoreCase(Shift shift, String statusCode);

    @Query("SELECT COALESCE(SUM(r.totalValue), 0) FROM Rental r WHERE (r.closingShift = :shift OR (r.closingShift IS NULL AND r.shift = :shift)) AND UPPER(r.status.code) = UPPER(:statusCode)")
    BigDecimal sumTotalValueByShiftAndStatusCode(@Param("shift") Shift shift, @Param("statusCode") String statusCode);
}
