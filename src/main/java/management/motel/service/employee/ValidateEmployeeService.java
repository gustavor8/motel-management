package management.motel.service.employee;

import lombok.RequiredArgsConstructor;
import management.motel.entity.Employee;
import management.motel.exception.BusinessException;
import management.motel.exception.ResourceNotFoundException;
import management.motel.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ValidateEmployeeService {

    private final EmployeeRepository employeeRepository;

    public Employee getActiveById(Long id) {
        return employeeRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + id));
    }

    public Employee getActiveByUsername(String username) {
        return employeeRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with username: " + username));
    }

    public Employee resolveEmployee(String username, Long fallbackId) {
        return Optional.ofNullable(username)
                .filter(u -> !u.isBlank())
                .flatMap(employeeRepository::findByUsername)
                .or(() -> Optional.ofNullable(fallbackId).flatMap(employeeRepository::findByIdAndActiveTrue))
                .orElseThrow(() -> new BusinessException("An employee must be associated with this operation"));
    }

    public void validateUsernameUnique(String username) {
        if (employeeRepository.existsByUsername(username)) {
            throw new BusinessException("Username is already taken: " + username);
        }
    }

    public void validateUsernameUniqueForUpdate(String currentUsername, String newUsername) {
        if (!currentUsername.equalsIgnoreCase(newUsername) && employeeRepository.existsByUsername(newUsername)) {
            throw new BusinessException("Username is already taken: " + newUsername);
        }
    }
}
