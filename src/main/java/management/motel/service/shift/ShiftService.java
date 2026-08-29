package management.motel.service.shift;

import lombok.RequiredArgsConstructor;
import management.motel.dto.request.ShiftCloseRequest;
import management.motel.dto.request.ShiftRequest;
import management.motel.dto.request.filter.ShiftFilterRequest;
import management.motel.dto.response.ShiftResponse;
import management.motel.entity.Employee;
import management.motel.entity.Shift;
import management.motel.entity.ShiftStatus;
import management.motel.enums.RentalStatusEnum;
import management.motel.enums.ShiftStatusEnum;
import management.motel.mapper.ShiftMapper;
import management.motel.repository.RentalRepository;
import management.motel.repository.ShiftRepository;
import management.motel.service.employee.ValidateEmployeeService;
import management.motel.specification.ShiftSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final RentalRepository rentalRepository;
    private final ShiftMapper shiftMapper;
    private final ValidateShiftService validateShiftService;
    private final ValidateEmployeeService validateEmployeeService;

    @Transactional(readOnly = true)
    public Page<ShiftResponse> findAll(ShiftFilterRequest filter, Pageable pageable) {
        Specification<Shift> spec = ShiftSpecification.withFilter(filter);
        return shiftRepository.findAll(spec, pageable).map(shiftMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ShiftResponse findOpenShift() {
        Shift shift = validateShiftService.getOpenShiftEntity();
        return shiftMapper.toResponse(shift);
    }

    @Transactional
    public ShiftResponse openShift(ShiftRequest request, String username) {
        validateShiftService.validateNoOpenShiftExists();

        Employee employee = validateEmployeeService.resolveEmployee(username, request != null ? request.getEmployeeId() : null);
        ShiftStatus openStatus = validateShiftService.getStatusByCode(ShiftStatusEnum.OPEN.getCode());

        Shift shift = Shift.builder()
                .startDateTime(LocalDateTime.now())
                .employee(employee)
                .status(openStatus)
                .notes(request != null ? request.getNotes() : null)
                .expectedBalance(BigDecimal.ZERO)
                .declaredBalance(BigDecimal.ZERO)
                .balanceDifference(BigDecimal.ZERO)
                .build();

        return shiftMapper.toResponse(shiftRepository.save(shift));
    }

    @Transactional
    public ShiftResponse closeShift(Long id, ShiftCloseRequest request, String username) {
        Shift shift = validateShiftService.getShiftById(id);
        validateShiftService.validateShiftIsOpen(shift);

        ShiftStatus closedStatus = validateShiftService.getStatusByCode(ShiftStatusEnum.CLOSED.getCode());

        BigDecimal expected = rentalRepository.sumTotalValueByShiftAndStatusCode(shift, RentalStatusEnum.FINISHED.getCode());
        if (expected == null) {
            expected = BigDecimal.ZERO;
        }

        BigDecimal declared = (request != null && request.getDeclaredBalance() != null) ? request.getDeclaredBalance() : BigDecimal.ZERO;
        BigDecimal difference = declared.subtract(expected);

        shift.setEndDateTime(LocalDateTime.now());
        shift.setStatus(closedStatus);
        shift.setExpectedBalance(expected);
        shift.setDeclaredBalance(declared);
        shift.setBalanceDifference(difference);

        if (request != null && request.getNotes() != null && !request.getNotes().isBlank()) {
            shift.setNotes(request.getNotes());
        }

        return shiftMapper.toResponse(shiftRepository.save(shift));
    }

    public Shift getCurrentOpenShiftEntity() {
        return validateShiftService.getOpenShiftEntity();
    }
}
