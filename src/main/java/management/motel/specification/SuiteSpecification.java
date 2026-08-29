package management.motel.specification;

import management.motel.dto.request.filter.SuiteFilterRequest;
import management.motel.entity.BaseEntity;
import management.motel.entity.Suite;
import management.motel.entity.SuiteStatus;
import management.motel.entity.SuiteType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class SuiteSpecification {

    public static Specification<Suite> hasNumber(Integer number) {
        return (root, query, cb) -> {
            if (number == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(Suite.Fields.number), number);
        };
    }

    public static Specification<Suite> hasTypeId(Long typeId) {
        return (root, query, cb) -> {
            if (typeId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(Suite.Fields.type).get(SuiteType.Fields.id), typeId);
        };
    }

    public static Specification<Suite> hasTypeCode(String typeCode) {
        return (root, query, cb) -> {
            if (typeCode == null || typeCode.isBlank()) {
                return cb.conjunction();
            }
            return cb.equal(cb.upper(root.get(Suite.Fields.type).get(SuiteType.Fields.code)), typeCode.toUpperCase());
        };
    }

    public static Specification<Suite> hourlyRateGreaterThanOrEqual(BigDecimal minHourlyRate) {
        return (root, query, cb) -> {
            if (minHourlyRate == null) {
                return cb.conjunction();
            }
            return cb.greaterThanOrEqualTo(root.get(Suite.Fields.hourlyRate), minHourlyRate);
        };
    }

    public static Specification<Suite> hourlyRateLessThanOrEqual(BigDecimal maxHourlyRate) {
        return (root, query, cb) -> {
            if (maxHourlyRate == null) {
                return cb.conjunction();
            }
            return cb.lessThanOrEqualTo(root.get(Suite.Fields.hourlyRate), maxHourlyRate);
        };
    }

    public static Specification<Suite> hasStatusId(Long statusId) {
        return (root, query, cb) -> {
            if (statusId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(Suite.Fields.status).get(SuiteStatus.Fields.id), statusId);
        };
    }

    public static Specification<Suite> hasStatusCode(String statusCode) {
        return (root, query, cb) -> {
            if (statusCode == null || statusCode.isBlank()) {
                return cb.conjunction();
            }
            return cb.equal(cb.upper(root.get(Suite.Fields.status).get(SuiteStatus.Fields.code)), statusCode.toUpperCase());
        };
    }

    public static Specification<Suite> hasDescription(String description) {
        return (root, query, cb) -> {
            if (description == null || description.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get(Suite.Fields.description)), "%" + description.toLowerCase() + "%");
        };
    }

    public static Specification<Suite> isActive(Boolean active) {
        return (root, query, cb) -> {
            if (active == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(BaseEntity.Fields.active), active);
        };
    }

    public static Specification<Suite> withFilter(SuiteFilterRequest filter) {
        Specification<Suite> spec = (root, query, cb) -> cb.conjunction();
        if (filter == null) {
            return spec;
        }
        return spec
                .and(hasNumber(filter.getNumber()))
                .and(hasTypeId(filter.getTypeId()))
                .and(hasTypeCode(filter.getTypeCode()))
                .and(hourlyRateGreaterThanOrEqual(filter.getMinHourlyRate()))
                .and(hourlyRateLessThanOrEqual(filter.getMaxHourlyRate()))
                .and(hasStatusId(filter.getStatusId()))
                .and(hasStatusCode(filter.getStatusCode()))
                .and(hasDescription(filter.getDescription()))
                .and(isActive(filter.getActive()));
    }
}
