package management.motel.service.lookup;

import lombok.RequiredArgsConstructor;
import management.motel.entity.*;
import management.motel.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LookupService {

    private final SuiteTypeRepository suiteTypeRepository;
    private final SuiteStatusRepository suiteStatusRepository;
    private final ShiftStatusRepository shiftStatusRepository;
    private final RentalStatusRepository rentalStatusRepository;
    private final MovementTypeRepository movementTypeRepository;

    @Transactional(readOnly = true)
    public List<SuiteType> getSuiteTypes() {
        return suiteTypeRepository.findAllByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<SuiteStatus> getSuiteStatuses() {
        return suiteStatusRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ShiftStatus> getShiftStatuses() {
        return shiftStatusRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<RentalStatus> getRentalStatuses() {
        return rentalStatusRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<MovementType> getMovementTypes() {
        return movementTypeRepository.findAll();
    }
}
