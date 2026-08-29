package management.motel.specification;

import management.motel.dto.request.filter.StockMovementFilterRequest;
import management.motel.entity.Employee;
import management.motel.entity.MovementType;
import management.motel.entity.Product;
import management.motel.entity.StockMovement;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class StockMovementSpecification {

    public static Specification<StockMovement> hasProductId(Long productId) {
        return (root, query, cb) -> {
            if (productId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(StockMovement.Fields.product).get(Product.Fields.id), productId);
        };
    }

    public static Specification<StockMovement> hasTypeId(Long typeId) {
        return (root, query, cb) -> {
            if (typeId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(StockMovement.Fields.type).get(MovementType.Fields.id), typeId);
        };
    }

    public static Specification<StockMovement> hasTypeCode(String typeCode) {
        return (root, query, cb) -> {
            if (typeCode == null || typeCode.isBlank()) {
                return cb.conjunction();
            }
            return cb.equal(cb.upper(root.get(StockMovement.Fields.type).get(MovementType.Fields.code)), typeCode.toUpperCase());
        };
    }

    public static Specification<StockMovement> hasEmployeeId(Long employeeId) {
        return (root, query, cb) -> {
            if (employeeId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(StockMovement.Fields.employee).get(Employee.Fields.id), employeeId);
        };
    }

    public static Specification<StockMovement> dateTimeAfterOrEqual(LocalDateTime fromDate) {
        return (root, query, cb) -> {
            if (fromDate == null) {
                return cb.conjunction();
            }
            return cb.greaterThanOrEqualTo(root.get(StockMovement.Fields.dateTime), fromDate);
        };
    }

    public static Specification<StockMovement> dateTimeBeforeOrEqual(LocalDateTime toDate) {
        return (root, query, cb) -> {
            if (toDate == null) {
                return cb.conjunction();
            }
            return cb.lessThanOrEqualTo(root.get(StockMovement.Fields.dateTime), toDate);
        };
    }

    public static Specification<StockMovement> withFilter(StockMovementFilterRequest filter) {
        Specification<StockMovement> spec = (root, query, cb) -> cb.conjunction();
        if (filter == null) {
            return spec;
        }
        return spec
                .and(hasProductId(filter.getProductId()))
                .and(hasTypeId(filter.getTypeId()))
                .and(hasTypeCode(filter.getTypeCode()))
                .and(hasEmployeeId(filter.getEmployeeId()))
                .and(dateTimeAfterOrEqual(filter.getFromDate()))
                .and(dateTimeBeforeOrEqual(filter.getToDate()));
    }
}
