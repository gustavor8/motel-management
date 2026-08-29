package management.motel.repository;

import management.motel.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {
    Optional<Employee> findByUsername(String username);
    Optional<Employee> findByIdAndActiveTrue(Long id);
    List<Employee> findAllByActiveTrue();
    boolean existsByUsername(String username);
}
