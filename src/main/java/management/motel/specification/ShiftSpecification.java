package management.motel.specification;

import management.motel.dto.request.filter.ShiftFilterRequest;
import management.motel.entity.Employee;
import management.motel.entity.Shift;
import management.motel.entity.ShiftStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class ShiftSpecification {

    public static Specification<Shift> hasEmployeeId(Long employeeId) {
        return (root, query, cb) -> {
            if (employeeId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(Shift.Fields.employee).get(Employee.Fields.id), employeeId);
        };
    }

    public static Specification<Shift> hasStatusId(Long statusId) {
        return (root, query, cb) -> {
            if (statusId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(Shift.Fields.status).get(ShiftStatus.Fields.id), statusId);
        };
    }

    public static Specification<Shift> hasStatusCode(String statusCode) {
        return (root, query, cb) -> {
            if (statusCode == null || statusCode.isBlank()) {
                return cb.conjunction();
            }
            return cb.equal(cb.upper(root.get(Shift.Fields.status).get(ShiftStatus.Fields.code)), statusCode.toUpperCase());
        };
    }

    public static Specification<Shift> startDateTimeAfterOrEqual(LocalDateTime startFrom) {
        return (root, query, cb) -> {
            if (startFrom == null) {
                return cb.conjunction();
            }
            return cb.greaterThanOrEqualTo(root.get(Shift.Fields.startDateTime), startFrom);
        };
    }

    public static Specification<Shift> startDateTimeBeforeOrEqual(LocalDateTime startTo) {
        return (root, query, cb) -> {
            if (startTo == null) {
                return cb.conjunction();
            }
            return cb.lessThanOrEqualTo(root.get(Shift.Fields.startDateTime), startTo);
        };
    }

    public static Specification<Shift> withFilter(ShiftFilterRequest filter) {
        Specification<Shift> spec = (root, query, cb) -> cb.conjunction();
        if (filter == null) {
            return spec;
        }
        return spec
                .and(hasEmployeeId(filter.getEmployeeId()))
                .and(hasStatusId(filter.getStatusId()))
                .and(hasStatusCode(filter.getStatusCode()))
                .and(startDateTimeAfterOrEqual(filter.getStartFrom()))
                .and(startDateTimeBeforeOrEqual(filter.getStartTo()));
    }
}
