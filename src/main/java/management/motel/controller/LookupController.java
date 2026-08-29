package management.motel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import management.motel.entity.*;
import management.motel.service.lookup.LookupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/lookup")
@RequiredArgsConstructor
@Tag(name = "Lookups", description = "Database lookup tables (Suite types, Suite statuses, Shift statuses, Rental statuses, Movement types)")
public class LookupController {

    private final LookupService lookupService;

    @GetMapping("/suite-types")
    @Operation(summary = "Get active suite types")
    public ResponseEntity<List<SuiteType>> getSuiteTypes() {
        return ResponseEntity.ok(lookupService.getSuiteTypes());
    }

    @GetMapping("/suite-statuses")
    @Operation(summary = "Get suite statuses")
    public ResponseEntity<List<SuiteStatus>> getSuiteStatuses() {
        return ResponseEntity.ok(lookupService.getSuiteStatuses());
    }

    @GetMapping("/shift-statuses")
    @Operation(summary = "Get shift statuses")
    public ResponseEntity<List<ShiftStatus>> getShiftStatuses() {
        return ResponseEntity.ok(lookupService.getShiftStatuses());
    }

    @GetMapping("/rental-statuses")
    @Operation(summary = "Get rental statuses")
    public ResponseEntity<List<RentalStatus>> getRentalStatuses() {
        return ResponseEntity.ok(lookupService.getRentalStatuses());
    }

    @GetMapping("/movement-types")
    @Operation(summary = "Get stock movement types")
    public ResponseEntity<List<MovementType>> getMovementTypes() {
        return ResponseEntity.ok(lookupService.getMovementTypes());
    }
}
