package management.motel.specification;

import management.motel.dto.request.filter.RentalFilterRequest;
import management.motel.entity.Employee;
import management.motel.entity.Rental;
import management.motel.entity.RentalStatus;
import management.motel.entity.Shift;
import management.motel.entity.Suite;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class RentalSpecification {

    public static Specification<Rental> hasSuiteId(Long suiteId) {
        return (root, query, cb) -> {
            if (suiteId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(Rental.Fields.suite).get(Suite.Fields.id), suiteId);
        };
    }

    public static Specification<Rental> hasSuiteNumber(Integer suiteNumber) {
        return (root, query, cb) -> {
            if (suiteNumber == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(Rental.Fields.suite).get(Suite.Fields.number), suiteNumber);
        };
    }

    public static Specification<Rental> hasRentedById(Long rentedById) {
        return (root, query, cb) -> {
            if (rentedById == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(Rental.Fields.rentedBy).get(Employee.Fields.id), rentedById);
        };
    }

    public static Specification<Rental> hasClosedById(Long closedById) {
        return (root, query, cb) -> {
            if (closedById == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(Rental.Fields.closedBy).get(Employee.Fields.id), closedById);
        };
    }

    public static Specification<Rental> hasShiftId(Long shiftId) {
        return (root, query, cb) -> {
            if (shiftId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(Rental.Fields.shift).get(Shift.Fields.id), shiftId);
        };
    }

    public static Specification<Rental> hasStatusId(Long statusId) {
        return (root, query, cb) -> {
            if (statusId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(Rental.Fields.status).get(RentalStatus.Fields.id), statusId);
        };
    }

    public static Specification<Rental> hasStatusCode(String statusCode) {
        return (root, query, cb) -> {
            if (statusCode == null || statusCode.isBlank()) {
                return cb.conjunction();
            }
            return cb.equal(cb.upper(root.get(Rental.Fields.status).get(RentalStatus.Fields.code)), statusCode.toUpperCase());
        };
    }

    public static Specification<Rental> startTimeAfterOrEqual(LocalDateTime startFrom) {
        return (root, query, cb) -> {
            if (startFrom == null) {
                return cb.conjunction();
            }
            return cb.greaterThanOrEqualTo(root.get(Rental.Fields.startTime), startFrom);
        };
    }

    public static Specification<Rental> startTimeBeforeOrEqual(LocalDateTime startTo) {
        return (root, query, cb) -> {
            if (startTo == null) {
                return cb.conjunction();
            }
            return cb.lessThanOrEqualTo(root.get(Rental.Fields.startTime), startTo);
        };
    }

    public static Specification<Rental> withFilter(RentalFilterRequest filter) {
        Specification<Rental> spec = (root, query, cb) -> cb.conjunction();
        if (filter == null) {
            return spec;
        }
        return spec
                .and(hasSuiteId(filter.getSuiteId()))
                .and(hasSuiteNumber(filter.getSuiteNumber()))
                .and(hasRentedById(filter.getRentedById()))
                .and(hasClosedById(filter.getClosedById()))
                .and(hasShiftId(filter.getShiftId()))
                .and(hasStatusId(filter.getStatusId()))
                .and(hasStatusCode(filter.getStatusCode()))
                .and(startTimeAfterOrEqual(filter.getStartFrom()))
                .and(startTimeBeforeOrEqual(filter.getStartTo()));
    }
}
