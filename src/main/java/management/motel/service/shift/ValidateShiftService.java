package management.motel.service.shift;

import lombok.RequiredArgsConstructor;
import management.motel.entity.Shift;
import management.motel.entity.ShiftStatus;
import management.motel.enums.ShiftStatusEnum;
import management.motel.exception.BusinessException;
import management.motel.exception.ResourceNotFoundException;
import management.motel.repository.ShiftRepository;
import management.motel.repository.ShiftStatusRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValidateShiftService {

    private final ShiftRepository shiftRepository;
    private final ShiftStatusRepository shiftStatusRepository;

    public Shift getOpenShiftEntity() {
        ShiftStatus openStatus = getStatusByCode(ShiftStatusEnum.OPEN.getCode());
        return shiftRepository.findByStatus(openStatus)
                .orElseThrow(() -> new BusinessException("No shift is currently open. A shift must be open before performing this operation."));
    }

    public void validateNoOpenShiftExists() {
        ShiftStatus openStatus = getStatusByCode(ShiftStatusEnum.OPEN.getCode());
        if (shiftRepository.existsByStatus(openStatus)) {
            throw new BusinessException("Cannot open a new shift while another shift is still OPEN. Only one shift can be open at a time.");
        }
    }

    public Shift getShiftById(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found with ID: " + id));
    }

    public void validateShiftIsOpen(Shift shift) {
        if (!ShiftStatusEnum.OPEN.getCode().equalsIgnoreCase(shift.getStatus().getCode())) {
            throw new BusinessException("Shift is already CLOSED");
        }
    }

    public ShiftStatus getStatusByCode(String code) {
        return shiftStatusRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Shift status code not found: " + code));
    }
}
