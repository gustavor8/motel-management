package management.motel.specification;

import jakarta.persistence.criteria.Join;
import management.motel.dto.request.filter.EmployeeFilterRequest;
import management.motel.entity.BaseEntity;
import management.motel.entity.Employee;
import management.motel.entity.Role;
import org.springframework.data.jpa.domain.Specification;

public class EmployeeSpecification {

    public static Specification<Employee> hasName(String name) {
        return (root, query, cb) -> {
            if (name == null || name.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get(Employee.Fields.name)), "%" + name.toLowerCase() + "%");
        };
    }

    public static Specification<Employee> hasUsername(String username) {
        return (root, query, cb) -> {
            if (username == null || username.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get(Employee.Fields.username)), "%" + username.toLowerCase() + "%");
        };
    }

    public static Specification<Employee> isActive(Boolean active) {
        return (root, query, cb) -> {
            if (active == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(BaseEntity.Fields.active), active);
        };
    }

    public static Specification<Employee> hasRoleId(Long roleId) {
        return (root, query, cb) -> {
            if (roleId == null) {
                return cb.conjunction();
            }
            query.distinct(true);
            Join<Employee, Role> rolesJoin = root.join(Employee.Fields.roles);
            return cb.equal(rolesJoin.get(Role.Fields.id), roleId);
        };
    }

    public static Specification<Employee> withFilter(EmployeeFilterRequest filter) {
        Specification<Employee> spec = (root, query, cb) -> cb.conjunction();
        if (filter == null) {
            return spec;
        }
        return spec
                .and(hasName(filter.getName()))
                .and(hasUsername(filter.getUsername()))
                .and(isActive(filter.getActive()))
                .and(hasRoleId(filter.getRoleId()));
    }
}
