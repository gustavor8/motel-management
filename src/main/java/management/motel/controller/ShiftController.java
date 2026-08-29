package management.motel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import management.motel.dto.request.ShiftCloseRequest;
import management.motel.dto.request.ShiftRequest;
import management.motel.dto.request.filter.ShiftFilterRequest;
import management.motel.dto.response.ShiftResponse;
import management.motel.service.shift.ShiftService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
@Tag(name = "Shifts", description = "Shift management enforcing single open shift business rule and cash reconciliation")
public class ShiftController {

    private final ShiftService shiftService;

    @GetMapping
    @Operation(summary = "Search shifts", description = "Search shifts using Criteria API Specification filter DTO")
    public ResponseEntity<Page<ShiftResponse>> findAll(
            @Valid @ModelAttribute ShiftFilterRequest filter,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(shiftService.findAll(filter, pageable));
    }

    @GetMapping("/open")
    @Operation(summary = "Get current open shift", description = "Returns the single currently OPEN shift")
    public ResponseEntity<ShiftResponse> findOpenShift() {
        return ResponseEntity.ok(shiftService.findOpenShift());
    }

    @PostMapping("/open")
    @Operation(summary = "Open shift", description = "Opens a new shift automatically linked to authenticated employee. Fails if another shift is already OPEN.")
    public ResponseEntity<ShiftResponse> openShift(
            @Valid @RequestBody(required = false) ShiftRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shiftService.openShift(request, authentication != null ? authentication.getName() : null));
    }

    @PutMapping("/{id}/close")
    @Operation(summary = "Close shift with cash reconciliation", description = "Closes active shift, calculates expected revenue from shift rentals, compares with declared physical balance, and records balance difference")
    public ResponseEntity<ShiftResponse> closeShift(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) ShiftCloseRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(shiftService.closeShift(id, request, authentication != null ? authentication.getName() : null));
    }
}
