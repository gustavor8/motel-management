package management.motel.controller;

import management.motel.dto.response.DashboardResponse;
import management.motel.dto.response.OccupancyMetricsResponse;
import management.motel.dto.response.PeriodFinancialResponse;
import management.motel.security.CustomUserDetailsService;
import management.motel.security.JwtTokenProvider;
import management.motel.service.dashboard.DashboardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = DashboardController.class)
@AutoConfigureMockMvc(addFilters = false)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @DisplayName("GET /api/dashboard should return full dashboard response with date filters")
    void getDashboardOverview_WithDateFilter() throws Exception {
        PeriodFinancialResponse periodResp = PeriodFinancialResponse.builder()
                .startDate(LocalDateTime.of(2026, 8, 1, 0, 0))
                .endDate(LocalDateTime.of(2026, 8, 31, 23, 59, 59))
                .closedRentalsCount(10L)
                .totalRevenue(new BigDecimal("1500.00"))
                .roomRevenue(new BigDecimal("1200.00"))
                .consumptionRevenue(new BigDecimal("300.00"))
                .build();

        DashboardResponse dashboardResp = DashboardResponse.builder()
                .occupancyMetrics(OccupancyMetricsResponse.builder().totalSuites(10L).occupiedSuites(2L).build())
                .periodFinancials(periodResp)
                .lowStockAlertsCount(3L)
                .build();

        when(dashboardService.getDashboardOverview(any())).thenReturn(dashboardResp);

        mockMvc.perform(get("/api/dashboard")
                        .param("initialDate", "01/08/2026")
                        .param("finalDate", "31/08/2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lowStockAlertsCount").value(3))
                .andExpect(jsonPath("$.periodFinancials.closedRentalsCount").value(10))
                .andExpect(jsonPath("$.periodFinancials.totalRevenue").value(1500.00));
    }

    @Test
    @DisplayName("GET /api/dashboard/period-financials should return period financials")
    void getPeriodFinancials() throws Exception {
        PeriodFinancialResponse periodResp = PeriodFinancialResponse.builder()
                .startDate(LocalDateTime.of(2026, 8, 1, 0, 0))
                .endDate(LocalDateTime.of(2026, 8, 31, 23, 59, 59))
                .closedRentalsCount(5L)
                .totalRevenue(new BigDecimal("800.00"))
                .build();

        when(dashboardService.getPeriodFinancials(any())).thenReturn(periodResp);

        mockMvc.perform(get("/api/dashboard/period-financials")
                        .param("startDate", "01/08/2026 00:00")
                        .param("endDate", "31/08/2026 23:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.closedRentalsCount").value(5))
                .andExpect(jsonPath("$.totalRevenue").value(800.00));
    }
}
