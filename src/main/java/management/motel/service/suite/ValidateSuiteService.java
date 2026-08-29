package management.motel.service.suite;

import lombok.RequiredArgsConstructor;
import management.motel.entity.Suite;
import management.motel.entity.SuiteStatus;
import management.motel.entity.SuiteType;
import management.motel.enums.SuiteStatusEnum;
import management.motel.exception.BusinessException;
import management.motel.exception.ResourceNotFoundException;
import management.motel.repository.SuiteRepository;
import management.motel.repository.SuiteStatusRepository;
import management.motel.repository.SuiteTypeRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValidateSuiteService {

    private final SuiteRepository suiteRepository;
    private final SuiteTypeRepository suiteTypeRepository;
    private final SuiteStatusRepository suiteStatusRepository;

    public Suite getActiveById(Long id) {
        return suiteRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Suite not found with ID: " + id));
    }

    public void validateNumberUnique(Integer number) {
        if (suiteRepository.existsByNumber(number)) {
            throw new BusinessException("Suite number " + number + " already exists");
        }
    }

    public void validateNumberUniqueForUpdate(Integer currentNumber, Integer newNumber) {
        if (!currentNumber.equals(newNumber) && suiteRepository.existsByNumber(newNumber)) {
            throw new BusinessException("Suite number " + newNumber + " already exists");
        }
    }

    public void validateSuiteAvailable(Suite suite) {
        if (!SuiteStatusEnum.AVAILABLE.getCode().equalsIgnoreCase(suite.getStatus().getCode())) {
            throw new BusinessException("Suite #" + suite.getNumber() + " is not AVAILABLE (current status: " + suite.getStatus().getCode() + ")");
        }
    }

    public SuiteType getTypeById(Long typeId) {
        return suiteTypeRepository.findById(typeId)
                .orElseThrow(() -> new ResourceNotFoundException("Suite type not found with ID: " + typeId));
    }

    public SuiteStatus getStatusByCode(String code) {
        return suiteStatusRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Suite status not found with code: " + code));
    }
}
