package management.motel.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import management.motel.dto.response.AuditRevisionResponse;
import management.motel.service.audit.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
@Tag(name = "Audit", description = "Hibernate Envers historical audit revision log inspection")
public class AuditController {

    private final AuditService auditService;

    @GetMapping("/revisions/{entity}/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Get entity revision history", description = "Returns all historical snapshots, modification timestamps, users and revision types (ADD, MOD, DEL) for a given entity and ID")
    public ResponseEntity<List<AuditRevisionResponse<?>>> getRevisions(
            @PathVariable String entity,
            @PathVariable Long id) {
        return ResponseEntity.ok(auditService.getRevisions(entity, id));
    }
}
