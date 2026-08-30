package management.motel.service.dashboard;

import management.motel.dto.request.filter.DashboardFilterRequest;
import management.motel.dto.response.DashboardResponse;
import management.motel.dto.response.PeriodFinancialResponse;
import management.motel.entity.Consumption;
import management.motel.entity.Rental;
import management.motel.entity.Shift;
import management.motel.enums.RentalTypeEnum;
import management.motel.repository.ProductRepository;
import management.motel.repository.RentalRepository;
import management.motel.repository.ShiftRepository;
import management.motel.repository.SuiteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private SuiteRepository suiteRepository;

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private ShiftRepository shiftRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private DashboardService dashboardService;

    private LocalDateTime start;
    private LocalDateTime end;

    @BeforeEach
    void setUp() {
        start = LocalDateTime.of(2026, 8, 1, 0, 0);
        end = LocalDateTime.of(2026, 8, 31, 23, 59);
    }

    @Test
    @DisplayName("Should return full dashboard overview including period financials filtered by date")
    void getDashboardOverview_WithDateFilter() {
        DashboardFilterRequest filter = DashboardFilterRequest.builder()
                .startDate(start)
                .endDate(end)
                .build();

        when(productRepository.countLowStockProducts()).thenReturn(2L);
        when(suiteRepository.countByActiveTrue()).thenReturn(10L);

        Rental rental = Rental.builder()
                .id(1L)
                .totalValue(new BigDecimal("150.00"))
                .discountAmount(BigDecimal.ZERO)
                .startTime(start.plusHours(2))
                .endTime(start.plusHours(4))
                .rentalType(RentalTypeEnum.HOURLY)
                .consumption(Consumption.builder().totalValue(new BigDecimal("30.00")).build())
                .build();

        when(rentalRepository.findFinishedRentalsInPeriod(anyString(), any(), any()))
                .thenReturn(List.of(rental));
        when(rentalRepository.findActiveRentalsInPeriod(anyString(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(rentalRepository.countTotalRentalsInPeriod(any(), any())).thenReturn(1L);
        when(shiftRepository.countShiftsInPeriod(any(), any())).thenReturn(1L);

        DashboardResponse overview = dashboardService.getDashboardOverview(filter);

        assertThat(overview).isNotNull();
        assertThat(overview.getLowStockAlertsCount()).isEqualTo(2L);
        assertThat(overview.getPeriodFinancials()).isNotNull();

        PeriodFinancialResponse period = overview.getPeriodFinancials();
        assertThat(period.getClosedRentalsCount()).isEqualTo(1L);
        assertThat(period.getTotalRevenue()).isEqualByComparingTo("150.00");
        assertThat(period.getConsumptionRevenue()).isEqualByComparingTo("30.00");
        assertThat(period.getRoomRevenue()).isEqualByComparingTo("120.00");
        assertThat(period.getAverageTicket()).isEqualByComparingTo("150.00");
    }

    @Test
    @DisplayName("Should accept LocalDate filters and calculate effective period correctly")
    void getPeriodFinancials_WithLocalDateFilter() {
        DashboardFilterRequest filter = DashboardFilterRequest.builder()
                .initialDate(LocalDate.of(2026, 8, 10))
                .finalDate(LocalDate.of(2026, 8, 15))
                .build();

        when(rentalRepository.findFinishedRentalsInPeriod(anyString(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(rentalRepository.findActiveRentalsInPeriod(anyString(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(rentalRepository.countTotalRentalsInPeriod(any(), any())).thenReturn(0L);
        when(shiftRepository.countShiftsInPeriod(any(), any())).thenReturn(0L);

        PeriodFinancialResponse period = dashboardService.getPeriodFinancials(filter);

        assertThat(period).isNotNull();
        assertThat(period.getStartDate()).isEqualTo(LocalDateTime.of(2026, 8, 10, 0, 0));
        assertThat(period.getClosedRentalsCount()).isZero();
        assertThat(period.getTotalRevenue()).isZero();
    }
}
