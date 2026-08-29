package management.motel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import management.motel.dto.request.StockMovementRequest;
import management.motel.dto.request.filter.StockMovementFilterRequest;
import management.motel.dto.response.StockMovementResponse;
import management.motel.service.stock.StockMovementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-movements")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
@Tag(name = "Stock Movements", description = "Audit log for inventory entries and exits with Specification filtering")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    @GetMapping
    @Operation(summary = "Search stock movements", description = "Search stock movement history using Criteria API Specification filter DTO")
    public ResponseEntity<Page<StockMovementResponse>> findAll(
            @Valid @ModelAttribute StockMovementFilterRequest filter,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(stockMovementService.findAll(filter, pageable));
    }

    @PostMapping("/entry")
    @Operation(summary = "Record stock entry", description = "Manually adds product inventory and records movement audit log")
    public ResponseEntity<StockMovementResponse> addEntry(
            @Valid @RequestBody StockMovementRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(stockMovementService.addEntry(request, authentication.getName()));
    }

    @PostMapping("/exit")
    @Operation(summary = "Record stock exit", description = "Manually removes product inventory and records movement audit log")
    public ResponseEntity<StockMovementResponse> addExit(
            @Valid @RequestBody StockMovementRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(stockMovementService.addExit(request, authentication.getName()));
    }
}
