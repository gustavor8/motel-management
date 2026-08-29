package management.motel.service.rental;

import lombok.RequiredArgsConstructor;
import management.motel.dto.request.ConsumptionItemRequest;
import management.motel.dto.request.RentalCloseRequest;
import management.motel.dto.request.RentalRequest;
import management.motel.dto.request.filter.RentalFilterRequest;
import management.motel.dto.response.RentalResponse;
import management.motel.entity.*;
import management.motel.enums.MovementTypeEnum;
import management.motel.enums.RentalStatusEnum;
import management.motel.enums.RentalTypeEnum;
import management.motel.enums.SuiteStatusEnum;
import management.motel.exception.ResourceNotFoundException;
import management.motel.mapper.RentalMapper;
import management.motel.repository.*;
import management.motel.service.employee.ValidateEmployeeService;
import management.motel.service.product.ValidateProductService;
import management.motel.service.shift.ValidateShiftService;
import management.motel.service.suite.ValidateSuiteService;
import management.motel.specification.RentalSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RentalService {

    public static final long GRACE_PERIOD_MINUTES = 10L;

    private final RentalRepository rentalRepository;
    private final SuiteRepository suiteRepository;
    private final ProductRepository productRepository;
    private final ConsumptionRepository consumptionRepository;
    private final StockMovementRepository stockMovementRepository;

    private final ValidateRentalService validateRentalService;
    private final ValidateSuiteService validateSuiteService;
    private final ValidateEmployeeService validateEmployeeService;
    private final ValidateProductService validateProductService;
    private final ValidateShiftService validateShiftService;

    private final RentalMapper rentalMapper;

    @Transactional(readOnly = true)
    public Page<RentalResponse> findAll(RentalFilterRequest filter, Pageable pageable) {
        Specification<Rental> spec = RentalSpecification.withFilter(filter);
        return rentalRepository.findAll(spec, pageable).map(rentalMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public RentalResponse findById(Long id) {
        Rental rental = validateRentalService.getRentalById(id);
        return rentalMapper.toResponse(rental);
    }

    @Transactional
    public RentalResponse startRental(RentalRequest request, String username) {
        Shift activeShift = validateShiftService.getOpenShiftEntity();
        Employee employee = validateEmployeeService.getActiveByUsername(username);
        Suite suite = validateSuiteService.getActiveById(request.getSuiteId());

        validateSuiteService.validateSuiteAvailable(suite);

        SuiteStatus occupiedStatus = validateRentalService.getSuiteStatusByCode(SuiteStatusEnum.OCCUPIED.getCode());
        suite.setStatus(occupiedStatus);
        suiteRepository.save(suite);

        RentalStatus inProgressStatus = validateRentalService.getRentalStatusByCode(RentalStatusEnum.IN_PROGRESS.getCode());
        RentalTypeEnum rentalType = request.getRentalType() != null ? request.getRentalType() : RentalTypeEnum.HOURLY;

        BigDecimal baseRate = (rentalType == RentalTypeEnum.OVERNIGHT)
                ? (suite.getOvernightRate() != null && suite.getOvernightRate().compareTo(BigDecimal.ZERO) > 0 ? suite.getOvernightRate() : suite.getHourlyRate().multiply(BigDecimal.valueOf(4)))
                : suite.getHourlyRate();

        Rental rental = Rental.builder()
                .suite(suite)
                .startTime(LocalDateTime.now())
                .rentedBy(employee)
                .shift(activeShift)
                .status(inProgressStatus)
                .rentalType(rentalType)
                .baseRateAtStart(baseRate)
                .discountAmount(BigDecimal.ZERO)
                .totalValue(BigDecimal.ZERO)
                .build();

        Rental savedRental = rentalRepository.save(rental);

        Consumption consumption = Consumption.builder()
                .rental(savedRental)
                .totalValue(BigDecimal.ZERO)
                .items(new ArrayList<>())
                .build();

        savedRental.setConsumption(consumptionRepository.save(consumption));

        return rentalMapper.toResponse(savedRental);
    }

    @Transactional
    public RentalResponse addItemToConsumption(Long rentalId, ConsumptionItemRequest request) {
        validateShiftService.getOpenShiftEntity();

        Rental rental = validateRentalService.getRentalInProgress(rentalId);
        Product product = validateProductService.getActiveById(request.getProductId());
        validateProductService.validateStock(product, request.getQuantity());

        product.setStockQuantity(product.getStockQuantity() - request.getQuantity());
        productRepository.save(product);

        MovementType exitType = validateRentalService.getMovementTypeByCode(MovementTypeEnum.EXIT.getCode());

        StockMovement movement = StockMovement.builder()
                .product(product)
                .type(exitType)
                .quantity(request.getQuantity())
                .reason("Rental #" + rental.getId() + " suite #" + rental.getSuite().getNumber() + " consumption")
                .employee(rental.getRentedBy())
                .dateTime(LocalDateTime.now())
                .build();
        stockMovementRepository.save(movement);

        Consumption consumption = rental.getConsumption();
        ConsumptionItem item = ConsumptionItem.builder()
                .consumption(consumption)
                .product(product)
                .quantity(request.getQuantity())
                .unitPrice(product.getPrice()) // Price snapshot at consumption time
                .build();

        consumption.getItems().add(item);
        recalculateConsumptionTotal(consumption);
        consumptionRepository.save(consumption);

        return rentalMapper.toResponse(rentalRepository.save(rental));
    }

    @Transactional
    public RentalResponse removeItemFromConsumption(Long rentalId, Long itemId, String username) {
        Employee currentUser = validateRentalService.validateAndGetManagerOrAdminUser(username);

        Rental rental = validateRentalService.getRentalInProgress(rentalId);
        Consumption consumption = rental.getConsumption();

        ConsumptionItem item = consumption.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item not found in consumption with ID: " + itemId));

        Product product = item.getProduct();
        product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        productRepository.save(product);

        MovementType entryType = validateRentalService.getMovementTypeByCode(MovementTypeEnum.ENTRY.getCode());

        StockMovement movement = StockMovement.builder()
                .product(product)
                .type(entryType)
                .quantity(item.getQuantity())
                .reason("Rental #" + rental.getId() + " item removed by " + currentUser.getName())
                .employee(currentUser)
                .dateTime(LocalDateTime.now())
                .build();
        stockMovementRepository.save(movement);

        consumption.getItems().remove(item);
        recalculateConsumptionTotal(consumption);
        consumptionRepository.save(consumption);

        return rentalMapper.toResponse(rentalRepository.save(rental));
    }

    @Transactional
    public RentalResponse closeRental(Long rentalId, RentalCloseRequest request, String username) {
        Shift activeShift = validateShiftService.getOpenShiftEntity();

        Rental rental = validateRentalService.getRentalInProgress(rentalId);
        Employee closingEmployee = validateEmployeeService.getActiveByUsername(username);

        LocalDateTime endTime = LocalDateTime.now();
        rental.setEndTime(endTime);
        rental.setClosedBy(closingEmployee);
        rental.setClosingShift(activeShift);

        BigDecimal discount = (request != null && request.getDiscountAmount() != null)
                ? request.getDiscountAmount()
                : BigDecimal.ZERO;
        rental.setDiscountAmount(discount);

        BigDecimal suiteCost = calculateRoomStayCost(rental, endTime);
        BigDecimal consumptionCost = rental.getConsumption() != null ? rental.getConsumption().getTotalValue() : BigDecimal.ZERO;
        BigDecimal subtotal = suiteCost.add(consumptionCost);
        BigDecimal total = subtotal.subtract(discount);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO;
        }

        rental.setTotalValue(total);

        RentalStatus finishedStatus = validateRentalService.getRentalStatusByCode(RentalStatusEnum.FINISHED.getCode());
        rental.setStatus(finishedStatus);

        Suite suite = rental.getSuite();
        SuiteStatus cleaningStatus = validateRentalService.getSuiteStatusByCode(SuiteStatusEnum.CLEANING.getCode());
        suite.setStatus(cleaningStatus);
        suiteRepository.save(suite);

        return rentalMapper.toResponse(rentalRepository.save(rental));
    }

    @Transactional
    public RentalResponse cancelRental(Long rentalId, String username) {
        Employee currentUser = validateRentalService.validateAndGetManagerOrAdminUser(username);
        Rental rental = validateRentalService.getRentalInProgress(rentalId);

        MovementType entryType = validateRentalService.getMovementTypeByCode(MovementTypeEnum.ENTRY.getCode());

        if (rental.getConsumption() != null && !rental.getConsumption().getItems().isEmpty()) {
            List<ConsumptionItem> items = new ArrayList<>(rental.getConsumption().getItems());
            for (ConsumptionItem item : items) {
                Product product = item.getProduct();
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productRepository.save(product);

                StockMovement movement = StockMovement.builder()
                        .product(product)
                        .type(entryType)
                        .quantity(item.getQuantity())
                        .reason("Rental #" + rental.getId() + " cancelled - stock restored")
                        .employee(currentUser)
                        .dateTime(LocalDateTime.now())
                        .build();
                stockMovementRepository.save(movement);
            }
            rental.getConsumption().getItems().clear();
            rental.getConsumption().setTotalValue(BigDecimal.ZERO);
            consumptionRepository.save(rental.getConsumption());
        }

        rental.setEndTime(LocalDateTime.now());
        rental.setClosedBy(currentUser);
        rental.setDiscountAmount(BigDecimal.ZERO);
        rental.setTotalValue(BigDecimal.ZERO);

        RentalStatus cancelledStatus = validateRentalService.getRentalStatusByCode(RentalStatusEnum.CANCELLED.getCode());
        rental.setStatus(cancelledStatus);

        Suite suite = rental.getSuite();
        SuiteStatus availableStatus = validateRentalService.getSuiteStatusByCode(SuiteStatusEnum.AVAILABLE.getCode());
        suite.setStatus(availableStatus);
        suiteRepository.save(suite);

        return rentalMapper.toResponse(rentalRepository.save(rental));
    }

    private BigDecimal calculateRoomStayCost(Rental rental, LocalDateTime endTime) {
        RentalTypeEnum type = rental.getRentalType() != null ? rental.getRentalType() : RentalTypeEnum.HOURLY;
        BigDecimal baseRate = rental.getBaseRateAtStart();

        Duration duration = Duration.between(rental.getStartTime(), endTime);
        long totalMinutes = Math.max(0, duration.toMinutes());

        if (type == RentalTypeEnum.HOURLY) {
            if (totalMinutes <= 60 + GRACE_PERIOD_MINUTES) {
                return baseRate;
            }

            long extraMinutes = totalMinutes - 60 - GRACE_PERIOD_MINUTES;
            long extraHours = (extraMinutes + 59) / 60;
            long totalHoursCharged = 1 + extraHours;

            return baseRate.multiply(BigDecimal.valueOf(totalHoursCharged));
        } else {
            long baseOvernightMinutes = 720L;
            if (totalMinutes <= baseOvernightMinutes + GRACE_PERIOD_MINUTES) {
                return baseRate;
            }

            long extraMinutes = totalMinutes - baseOvernightMinutes - GRACE_PERIOD_MINUTES;
            long extraHours = (extraMinutes + 59) / 60;

            BigDecimal hourlyExtraRate = baseRate.divide(BigDecimal.valueOf(4), 2, RoundingMode.HALF_UP);
            BigDecimal extraHoursCost = hourlyExtraRate.multiply(BigDecimal.valueOf(extraHours));

            return baseRate.add(extraHoursCost);
        }
    }

    private void recalculateConsumptionTotal(Consumption consumption) {
        BigDecimal total = consumption.getItems().stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        consumption.setTotalValue(total);
    }
}
