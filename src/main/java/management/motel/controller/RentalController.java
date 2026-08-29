package management.motel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import management.motel.dto.request.ConsumptionItemRequest;
import management.motel.dto.request.RentalCloseRequest;
import management.motel.dto.request.RentalRequest;
import management.motel.dto.request.filter.RentalFilterRequest;
import management.motel.dto.response.RentalResponse;
import management.motel.service.rental.RentalPdfService;
import management.motel.service.rental.RentalService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
@Tag(name = "Rentals", description = "Suite rental check-in, check-out, consumption management, PDF receipts, and Specification filtering")
public class RentalController {

    private final RentalService rentalService;
    private final RentalPdfService rentalPdfService;

    @GetMapping
    @Operation(summary = "Search rentals", description = "Search rentals using Criteria API Specification filter DTO")
    public ResponseEntity<Page<RentalResponse>> findAll(
            @Valid @ModelAttribute RentalFilterRequest filter,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(rentalService.findAll(filter, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get rental by ID")
    public ResponseEntity<RentalResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(rentalService.findById(id));
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "Get receipt PDF", description = "Generates and streams receipt PDF for rental stay and product consumption")
    public ResponseEntity<byte[]> generateReceiptPdf(@PathVariable Long id) {
        byte[] pdfBytes = rentalPdfService.generateReceiptPdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("inline", "comprovante-locacao-" + id + ".pdf");

        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }

    @PostMapping
    @Operation(summary = "Start rental (check-in)", description = "Starts a suite rental linked to current open shift")
    public ResponseEntity<RentalResponse> startRental(
            @Valid @RequestBody RentalRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rentalService.startRental(request, authentication.getName()));
    }

    @PostMapping("/{id}/consumption")
    @Operation(summary = "Add consumption item", description = "Adds a product item to rental consumption and decrements stock")
    public ResponseEntity<RentalResponse> addItemToConsumption(
            @PathVariable Long id,
            @Valid @RequestBody ConsumptionItemRequest request) {
        return ResponseEntity.ok(rentalService.addItemToConsumption(id, request));
    }

    @DeleteMapping("/{id}/consumption/items/{itemId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Remove consumption item", description = "Removes/cancels a consumption item and restores stock. Restricted to MANAGER and ADMIN roles.")
    public ResponseEntity<RentalResponse> removeItemFromConsumption(
            @PathVariable Long id,
            @PathVariable Long itemId,
            Authentication authentication) {
        return ResponseEntity.ok(rentalService.removeItemFromConsumption(id, itemId, authentication.getName()));
    }

    @PutMapping("/{id}/close")
    @Operation(summary = "Close rental (check-out)", description = "Encerrar aluguel: calculates stay cost + consumption total - discount, moves suite to CLEANING status")
    public ResponseEntity<RentalResponse> closeRental(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) RentalCloseRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(rentalService.closeRental(id, request, authentication.getName()));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Cancel rental", description = "Cancels active rental, restores all consumed product stock, and sets suite back to AVAILABLE. Restricted to MANAGER and ADMIN.")
    public ResponseEntity<RentalResponse> cancelRental(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(rentalService.cancelRental(id, authentication.getName()));
    }
}
