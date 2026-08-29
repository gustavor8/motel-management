package management.motel.service.dashboard;

import lombok.RequiredArgsConstructor;
import management.motel.dto.response.ActiveShiftFinancialResponse;
import management.motel.dto.response.DashboardResponse;
import management.motel.dto.response.OccupancyMetricsResponse;
import management.motel.entity.Rental;
import management.motel.entity.Shift;
import management.motel.enums.RentalStatusEnum;
import management.motel.enums.ShiftStatusEnum;
import management.motel.enums.SuiteStatusEnum;
import management.motel.repository.ProductRepository;
import management.motel.repository.RentalRepository;
import management.motel.repository.ShiftRepository;
import management.motel.repository.SuiteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final SuiteRepository suiteRepository;
    private final RentalRepository rentalRepository;
    private final ShiftRepository shiftRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardOverview() {
        return DashboardResponse.builder()
                .occupancyMetrics(getOccupancyMetrics())
                .activeShiftFinancials(getActiveShiftFinancials())
                .lowStockAlertsCount(productRepository.countLowStockProducts())
                .build();
    }

    @Transactional(readOnly = true)
    public OccupancyMetricsResponse getOccupancyMetrics() {
        long total = suiteRepository.countByActiveTrue();
        long occupied = suiteRepository.countByStatus_CodeIgnoreCaseAndActiveTrue(SuiteStatusEnum.OCCUPIED.getCode());
        long available = suiteRepository.countByStatus_CodeIgnoreCaseAndActiveTrue(SuiteStatusEnum.AVAILABLE.getCode());
        long cleaning = suiteRepository.countByStatus_CodeIgnoreCaseAndActiveTrue(SuiteStatusEnum.CLEANING.getCode());
        long maintenance = suiteRepository.countByStatus_CodeIgnoreCaseAndActiveTrue(SuiteStatusEnum.MAINTENANCE.getCode());

        double percentage = total > 0 ? ((double) occupied / total) * 100.0 : 0.0;
        percentage = Math.round(percentage * 10.0) / 10.0;

        return OccupancyMetricsResponse.builder()
                .totalSuites(total)
                .occupiedSuites(occupied)
                .availableSuites(available)
                .cleaningSuites(cleaning)
                .maintenanceSuites(maintenance)
                .occupancyPercentage(percentage)
                .build();
    }

    @Transactional(readOnly = true)
    public ActiveShiftFinancialResponse getActiveShiftFinancials() {
        Optional<Shift> activeShiftOpt = shiftRepository.findByStatus_CodeIgnoreCase(ShiftStatusEnum.OPEN.getCode());

        if (activeShiftOpt.isEmpty()) {
            return ActiveShiftFinancialResponse.builder()
                    .hasActiveShift(false)
                    .closedRentalsCount(0L)
                    .activeRentalsCount(0L)
                    .totalRevenue(BigDecimal.ZERO)
                    .roomRevenue(BigDecimal.ZERO)
                    .consumptionRevenue(BigDecimal.ZERO)
                    .build();
        }

        Shift shift = activeShiftOpt.get();
        List<Rental> closedRentals = rentalRepository.findAllByShiftAndStatus_CodeIgnoreCase(shift, RentalStatusEnum.FINISHED.getCode());
        long activeRentalsCount = rentalRepository.countByShiftAndStatus_CodeIgnoreCase(shift, RentalStatusEnum.IN_PROGRESS.getCode());

        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal consumptionRevenue = BigDecimal.ZERO;

        for (Rental r : closedRentals) {
            BigDecimal rentalTotal = r.getTotalValue() != null ? r.getTotalValue() : BigDecimal.ZERO;
            totalRevenue = totalRevenue.add(rentalTotal);

            if (r.getConsumption() != null && r.getConsumption().getTotalValue() != null) {
                consumptionRevenue = consumptionRevenue.add(r.getConsumption().getTotalValue());
            }
        }

        BigDecimal roomRevenue = totalRevenue.subtract(consumptionRevenue);
        if (roomRevenue.compareTo(BigDecimal.ZERO) < 0) {
            roomRevenue = BigDecimal.ZERO;
        }

        return ActiveShiftFinancialResponse.builder()
                .hasActiveShift(true)
                .shiftId(shift.getId())
                .employeeUsername(shift.getEmployee().getUsername())
                .employeeName(shift.getEmployee().getName())
                .startDateTime(shift.getStartDateTime())
                .closedRentalsCount((long) closedRentals.size())
                .activeRentalsCount(activeRentalsCount)
                .totalRevenue(totalRevenue)
                .roomRevenue(roomRevenue)
                .consumptionRevenue(consumptionRevenue)
                .build();
    }
}
