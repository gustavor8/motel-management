package management.motel.service.rental;

import lombok.RequiredArgsConstructor;
import management.motel.entity.*;
import management.motel.enums.RentalStatusEnum;
import management.motel.enums.RoleEnum;
import management.motel.exception.BusinessException;
import management.motel.exception.ResourceNotFoundException;
import management.motel.repository.MovementTypeRepository;
import management.motel.repository.RentalRepository;
import management.motel.repository.RentalStatusRepository;
import management.motel.repository.SuiteStatusRepository;
import management.motel.service.employee.ValidateEmployeeService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValidateRentalService {

    private final RentalRepository rentalRepository;
    private final RentalStatusRepository rentalStatusRepository;
    private final SuiteStatusRepository suiteStatusRepository;
    private final MovementTypeRepository movementTypeRepository;
    private final ValidateEmployeeService validateEmployeeService;

    public Rental getRentalById(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found with ID: " + id));
    }

    public Rental getRentalInProgress(Long id) {
        Rental rental = getRentalById(id);
        if (!RentalStatusEnum.IN_PROGRESS.getCode().equalsIgnoreCase(rental.getStatus().getCode())) {
            throw new BusinessException("Rental #" + id + " is not IN_PROGRESS");
        }
        return rental;
    }

    public Employee validateAndGetManagerOrAdminUser(String username) {
        Employee user = validateEmployeeService.getActiveByUsername(username);
        boolean isManagerOrAdmin = user.getRoles().stream()
                .map(Role::getName)
                .anyMatch(name -> RoleEnum.ADMIN.getCode().equalsIgnoreCase(name) || RoleEnum.MANAGER.getCode().equalsIgnoreCase(name));

        if (!isManagerOrAdmin) {
            throw new BusinessException("Permission denied: Only MANAGER or ADMIN can perform this action.");
        }
        return user;
    }

    public RentalStatus getRentalStatusByCode(String code) {
        return rentalStatusRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Rental status not found with code: " + code));
    }

    public SuiteStatus getSuiteStatusByCode(String code) {
        return suiteStatusRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Suite status not found with code: " + code));
    }

    public MovementType getMovementTypeByCode(String code) {
        return movementTypeRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Movement type not found with code: " + code));
    }
}
