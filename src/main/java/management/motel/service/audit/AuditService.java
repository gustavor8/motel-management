package management.motel.service.audit;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import management.motel.audit.AuditRevisionEntity;
import management.motel.dto.response.AuditRevisionResponse;
import management.motel.entity.*;
import management.motel.exception.BusinessException;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public <T> List<AuditRevisionResponse<T>> getRevisionsForEntity(Class<T> entityClass, Long entityId) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);

        List<?> rawResults = auditReader.createQuery()
                .forRevisionsOfEntity(entityClass, false, true)
                .add(AuditEntity.id().eq(entityId))
                .getResultList();

        List<AuditRevisionResponse<T>> revisions = new ArrayList<>();
        for (Object rawItem : rawResults) {
            if (rawItem instanceof Object[] array && array.length >= 3) {
                if (entityClass.isInstance(array[0])
                        && array[1] instanceof AuditRevisionEntity revEntity
                        && array[2] instanceof RevisionType revType) {

                    T entityInstance = entityClass.cast(array[0]);
                    LocalDateTime revDate = LocalDateTime.ofInstant(
                            Instant.ofEpochMilli(revEntity.getTimestamp()),
                            ZoneId.systemDefault()
                    );

                    revisions.add(AuditRevisionResponse.<T>builder()
                            .revisionId((long) revEntity.getId())
                            .revisionTimestamp(revDate)
                            .username(revEntity.getUsername())
                            .revisionType(revType.name())
                            .entityData(entityInstance)
                            .build());
                }
            }
        }

        return revisions;
    }

    @Transactional(readOnly = true)
    public List<AuditRevisionResponse<?>> getRevisions(String entityName, Long entityId) {
        if (entityName == null || entityName.isBlank()) {
            throw new BusinessException("Entity name is required");
        }
        return switch (entityName.toLowerCase()) {
            case "product", "products" -> new ArrayList<>(getRevisionsForEntity(Product.class, entityId));
            case "suite", "suites" -> new ArrayList<>(getRevisionsForEntity(Suite.class, entityId));
            case "rental", "rentals" -> new ArrayList<>(getRevisionsForEntity(Rental.class, entityId));
            case "shift", "shifts" -> new ArrayList<>(getRevisionsForEntity(Shift.class, entityId));
            case "employee", "employees" -> new ArrayList<>(getRevisionsForEntity(Employee.class, entityId));
            case "stockmovement", "stock-movement", "stockmovements" -> new ArrayList<>(getRevisionsForEntity(StockMovement.class, entityId));
            case "role", "roles" -> new ArrayList<>(getRevisionsForEntity(Role.class, entityId));
            default -> throw new BusinessException("Unknown audited entity type: " + entityName + ". Supported: product, suite, rental, shift, employee, stock-movement, role");
        };
    }
}
