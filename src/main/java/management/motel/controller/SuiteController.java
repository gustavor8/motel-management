package management.motel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import management.motel.dto.request.SuiteRequest;
import management.motel.dto.request.filter.SuiteFilterRequest;
import management.motel.dto.response.SuiteResponse;
import management.motel.service.suite.SuiteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/suites")
@RequiredArgsConstructor
@Tag(name = "Suites", description = "Dynamic suite management, status updates, and Specification filtering")
public class SuiteController {

    private final SuiteService suiteService;

    @GetMapping
    @Operation(summary = "Search suites", description = "Search suites using Criteria API Specification filter DTO")
    public ResponseEntity<Page<SuiteResponse>> findAll(
            @Valid @ModelAttribute SuiteFilterRequest filter,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(suiteService.findAll(filter, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get suite by ID")
    public ResponseEntity<SuiteResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(suiteService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Create suite dynamically")
    public ResponseEntity<SuiteResponse> create(@Valid @RequestBody SuiteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(suiteService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Update suite details")
    public ResponseEntity<SuiteResponse> update(@PathVariable Long id, @Valid @RequestBody SuiteRequest request) {
        return ResponseEntity.ok(suiteService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update suite status (AVAILABLE, OCCUPIED, CLEANING, MAINTENANCE)")
    public ResponseEntity<SuiteResponse> updateStatus(@PathVariable Long id, @RequestParam String statusCode) {
        return ResponseEntity.ok(suiteService.updateStatus(id, statusCode));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Deactivate suite (soft delete)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        suiteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
