package management.motel.service.stock;

import lombok.RequiredArgsConstructor;
import management.motel.dto.request.StockMovementRequest;
import management.motel.dto.request.filter.StockMovementFilterRequest;
import management.motel.dto.response.StockMovementResponse;
import management.motel.entity.Employee;
import management.motel.entity.MovementType;
import management.motel.entity.Product;
import management.motel.entity.StockMovement;
import management.motel.enums.MovementTypeEnum;
import management.motel.mapper.StockMovementMapper;
import management.motel.repository.ProductRepository;
import management.motel.repository.StockMovementRepository;
import management.motel.service.employee.ValidateEmployeeService;
import management.motel.service.product.ValidateProductService;
import management.motel.specification.StockMovementSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final StockMovementMapper stockMovementMapper;

    private final ValidateStockMovementService validateStockMovementService;
    private final ValidateProductService validateProductService;
    private final ValidateEmployeeService validateEmployeeService;

    @Transactional(readOnly = true)
    public Page<StockMovementResponse> findAll(StockMovementFilterRequest filter, Pageable pageable) {
        Specification<StockMovement> spec = StockMovementSpecification.withFilter(filter);
        return stockMovementRepository.findAll(spec, pageable).map(stockMovementMapper::toResponse);
    }

    @Transactional
    public StockMovementResponse addEntry(StockMovementRequest request, String username) {
        return processMovement(request, username, MovementTypeEnum.ENTRY.getCode());
    }

    @Transactional
    public StockMovementResponse addExit(StockMovementRequest request, String username) {
        return processMovement(request, username, MovementTypeEnum.EXIT.getCode());
    }

    private StockMovementResponse processMovement(StockMovementRequest request, String username, String typeCode) {
        Product product = validateProductService.getActiveById(request.getProductId());
        Employee employee = validateEmployeeService.getActiveByUsername(username);
        MovementType movementType = validateStockMovementService.getMovementTypeByCode(typeCode);

        if (MovementTypeEnum.ENTRY.getCode().equalsIgnoreCase(typeCode)) {
            product.setStockQuantity(product.getStockQuantity() + request.getQuantity());
        } else if (MovementTypeEnum.EXIT.getCode().equalsIgnoreCase(typeCode)) {
            validateProductService.validateStock(product, request.getQuantity());
            product.setStockQuantity(product.getStockQuantity() - request.getQuantity());
        }

        productRepository.save(product);

        StockMovement movement = StockMovement.builder()
                .product(product)
                .type(movementType)
                .quantity(request.getQuantity())
                .reason(request.getReason())
                .employee(employee)
                .dateTime(LocalDateTime.now())
                .build();

        return stockMovementMapper.toResponse(stockMovementRepository.save(movement));
    }
}
