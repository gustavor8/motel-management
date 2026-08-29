package management.motel.service.employee;

import lombok.RequiredArgsConstructor;
import management.motel.dto.request.EmployeeRequest;
import management.motel.dto.request.filter.EmployeeFilterRequest;
import management.motel.dto.response.EmployeeResponse;
import management.motel.entity.Employee;
import management.motel.entity.Role;
import management.motel.exception.BusinessException;
import management.motel.mapper.EmployeeMapper;
import management.motel.repository.EmployeeRepository;
import management.motel.repository.RoleRepository;
import management.motel.specification.EmployeeSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeMapper employeeMapper;
    private final ValidateEmployeeService validateEmployeeService;

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> findAll(EmployeeFilterRequest filter, Pageable pageable) {
        Specification<Employee> spec = EmployeeSpecification.withFilter(filter);
        return employeeRepository.findAll(spec, pageable).map(employeeMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        Employee employee = validateEmployeeService.getActiveById(id);
        return employeeMapper.toResponse(employee);
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        validateEmployeeService.validateUsernameUnique(request.getUsername());

        Set<Role> roles = new HashSet<>(roleRepository.findAllById(request.getRoleIds()));
        if (roles.isEmpty()) {
            throw new BusinessException("At least one valid role must be specified");
        }

        Employee employee = Employee.builder()
                .name(request.getName())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .active(true)
                .roles(roles)
                .build();

        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = validateEmployeeService.getActiveById(id);
        validateEmployeeService.validateUsernameUniqueForUpdate(employee.getUsername(), request.getUsername());

        Set<Role> roles = new HashSet<>(roleRepository.findAllById(request.getRoleIds()));
        if (roles.isEmpty()) {
            throw new BusinessException("At least one valid role must be specified");
        }

        employee.setName(request.getName());
        employee.setUsername(request.getUsername());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            employee.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        employee.setRoles(roles);

        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Transactional
    public void delete(Long id) {
        Employee employee = validateEmployeeService.getActiveById(id);
        employee.setDeletedAt(LocalDateTime.now());
        employeeRepository.save(employee);
    }
}
