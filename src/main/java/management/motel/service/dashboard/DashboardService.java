package management.motel.service.dashboard;

import lombok.RequiredArgsConstructor;
import management.motel.dto.request.filter.DashboardFilterRequest;
import management.motel.dto.response.*;
import management.motel.entity.Rental;
import management.motel.entity.Shift;
import management.motel.enums.RentalStatusEnum;
import management.motel.enums.RentalTypeEnum;
import management.motel.enums.ShiftStatusEnum;
import management.motel.enums.SuiteStatusEnum;
import management.motel.repository.ProductRepository;
import management.motel.repository.RentalRepository;
import management.motel.repository.ShiftRepository;
import management.motel.repository.SuiteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final SuiteRepository suiteRepository;
    private final RentalRepository rentalRepository;
    private final ShiftRepository shiftRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardOverview() {
        return getDashboardOverview(new DashboardFilterRequest());
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardOverview(DashboardFilterRequest filter) {
        return DashboardResponse.builder()
                .occupancyMetrics(getOccupancyMetrics())
                .activeShiftFinancials(getActiveShiftFinancials())
                .periodFinancials(getPeriodFinancials(filter))
                .lowStockAlertsCount(productRepository.countLowStockProducts())
                .build();
    }

    @Transactional(readOnly = true)
    public PeriodFinancialResponse getPeriodFinancials(DashboardFilterRequest filter) {
        LocalDateTime effectiveStart = filter != null ? filter.getEffectiveStartDate() : null;
        LocalDateTime effectiveEnd = filter != null ? filter.getEffectiveEndDate() : null;

        if (effectiveStart == null) {
            effectiveStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        }
        if (effectiveEnd == null) {
            effectiveEnd = LocalDate.now().atTime(LocalTime.MAX);
        }

        List<Rental> closedRentals = rentalRepository.findFinishedRentalsInPeriod(
                RentalStatusEnum.FINISHED.getCode(), effectiveStart, effectiveEnd);
        List<Rental> activeRentals = rentalRepository.findActiveRentalsInPeriod(
                RentalStatusEnum.IN_PROGRESS.getCode(), effectiveStart, effectiveEnd);
        long totalRentalsCount = rentalRepository.countTotalRentalsInPeriod(effectiveStart, effectiveEnd);
        long totalShiftsCount = shiftRepository.countShiftsInPeriod(effectiveStart, effectiveEnd);

        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal consumptionRevenue = BigDecimal.ZERO;
        BigDecimal totalDiscounts = BigDecimal.ZERO;

        Map<RentalTypeEnum, BigDecimal> typeRevenueMap = new EnumMap<>(RentalTypeEnum.class);
        Map<RentalTypeEnum, Long> typeCountMap = new EnumMap<>(RentalTypeEnum.class);
        Map<LocalDate, DailyAggregator> dailyMap = new TreeMap<>();

        for (Rental r : closedRentals) {
            BigDecimal rentalTotal = r.getTotalValue() != null ? r.getTotalValue() : BigDecimal.ZERO;
            BigDecimal discount = r.getDiscountAmount() != null ? r.getDiscountAmount() : BigDecimal.ZERO;
            BigDecimal consTotal = (r.getConsumption() != null && r.getConsumption().getTotalValue() != null)
                    ? r.getConsumption().getTotalValue()
                    : BigDecimal.ZERO;

            totalRevenue = totalRevenue.add(rentalTotal);
            totalDiscounts = totalDiscounts.add(discount);
            consumptionRevenue = consumptionRevenue.add(consTotal);

            RentalTypeEnum type = r.getRentalType() != null ? r.getRentalType() : RentalTypeEnum.HOURLY;
            typeRevenueMap.put(type, typeRevenueMap.getOrDefault(type, BigDecimal.ZERO).add(rentalTotal));
            typeCountMap.put(type, typeCountMap.getOrDefault(type, 0L) + 1);

            LocalDate date = r.getEndTime() != null ? r.getEndTime().toLocalDate() : r.getStartTime().toLocalDate();
            DailyAggregator agg = dailyMap.computeIfAbsent(date, DailyAggregator::new);
            agg.addRental(rentalTotal, consTotal);
        }

        BigDecimal roomRevenue = totalRevenue.subtract(consumptionRevenue);
        if (roomRevenue.compareTo(BigDecimal.ZERO) < 0) {
            roomRevenue = BigDecimal.ZERO;
        }

        BigDecimal averageTicket = closedRentals.isEmpty()
                ? BigDecimal.ZERO
                : totalRevenue.divide(BigDecimal.valueOf(closedRentals.size()), 2, RoundingMode.HALF_UP);

        List<RentalTypeFinancialResponse> revenueByRentalType = Arrays.stream(RentalTypeEnum.values())
                .map(t -> RentalTypeFinancialResponse.builder()
                        .rentalType(t)
                        .rentalsCount(typeCountMap.getOrDefault(t, 0L))
                        .totalRevenue(typeRevenueMap.getOrDefault(t, BigDecimal.ZERO))
                        .build())
                .collect(Collectors.toList());

        List<DailyFinancialResponse> dailyBreakdown = dailyMap.values().stream()
                .map(DailyAggregator::toResponse)
                .collect(Collectors.toList());

        return PeriodFinancialResponse.builder()
                .startDate(effectiveStart)
                .endDate(effectiveEnd)
                .closedRentalsCount((long) closedRentals.size())
                .activeRentalsCount((long) activeRentals.size())
                .totalRentalsCount(totalRentalsCount)
                .totalRevenue(totalRevenue)
                .roomRevenue(roomRevenue)
                .consumptionRevenue(consumptionRevenue)
                .totalDiscounts(totalDiscounts)
                .averageTicket(averageTicket)
                .totalShiftsCount(totalShiftsCount)
                .revenueByRentalType(revenueByRentalType)
                .dailyBreakdown(dailyBreakdown)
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

    private static class DailyAggregator {
        private final LocalDate date;
        private long closedCount = 0;
        private BigDecimal total = BigDecimal.ZERO;
        private BigDecimal consumption = BigDecimal.ZERO;

        public DailyAggregator(LocalDate date) {
            this.date = date;
        }

        public void addRental(BigDecimal rentalTotal, BigDecimal consTotal) {
            this.closedCount++;
            this.total = this.total.add(rentalTotal);
            this.consumption = this.consumption.add(consTotal);
        }

        public DailyFinancialResponse toResponse() {
            BigDecimal room = total.subtract(consumption);
            if (room.compareTo(BigDecimal.ZERO) < 0) {
                room = BigDecimal.ZERO;
            }
            return DailyFinancialResponse.builder()
                    .date(date)
                    .closedRentalsCount(closedCount)
                    .totalRevenue(total)
                    .roomRevenue(room)
                    .consumptionRevenue(consumption)
                    .build();
        }
    }
}
