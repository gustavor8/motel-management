package management.motel.service.stock;

import lombok.RequiredArgsConstructor;
import management.motel.entity.MovementType;
import management.motel.exception.ResourceNotFoundException;
import management.motel.repository.MovementTypeRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValidateStockMovementService {

    private final MovementTypeRepository movementTypeRepository;

    public MovementType getMovementTypeByCode(String code) {
        return movementTypeRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Movement type not found: " + code));
    }
}
