package management.motel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import management.motel.dto.request.filter.DashboardFilterRequest;
import management.motel.dto.response.ActiveShiftFinancialResponse;
import management.motel.dto.response.DashboardResponse;
import management.motel.dto.response.OccupancyMetricsResponse;
import management.motel.dto.response.PeriodFinancialResponse;
import management.motel.service.dashboard.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Real-time occupancy metrics, active shift financials, period financial metrics with date range filtering, and inventory replenishment alerts")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    @Operation(summary = "Get full dashboard overview", description = "Returns real-time occupancy rates, active shift financial progress, period financials (filtered by date range), and low-stock alert count")
    public ResponseEntity<DashboardResponse> getDashboardOverview(@Valid @ModelAttribute DashboardFilterRequest filter) {
        return ResponseEntity.ok(dashboardService.getDashboardOverview(filter));
    }

    @GetMapping("/occupancy")
    @Operation(summary = "Get real-time suite occupancy metrics", description = "Returns percentage and count of suites per status (OCCUPIED, AVAILABLE, CLEANING, MAINTENANCE)")
    public ResponseEntity<OccupancyMetricsResponse> getOccupancyMetrics() {
        return ResponseEntity.ok(dashboardService.getOccupancyMetrics());
    }

    @GetMapping("/financials")
    @Operation(summary = "Get active shift financial metrics", description = "Returns accumulated revenue (room stay vs minibar/consumption) for the open shift")
    public ResponseEntity<ActiveShiftFinancialResponse> getActiveShiftFinancials() {
        return ResponseEntity.ok(dashboardService.getActiveShiftFinancials());
    }

    @GetMapping("/period-financials")
    @Operation(summary = "Get period financial metrics by date range", description = "Returns financial indicators (revenue, tickets, modalities, daily breakdown) filtered by start and end dates")
    public ResponseEntity<PeriodFinancialResponse> getPeriodFinancials(@Valid @ModelAttribute DashboardFilterRequest filter) {
        return ResponseEntity.ok(dashboardService.getPeriodFinancials(filter));
    }
}
