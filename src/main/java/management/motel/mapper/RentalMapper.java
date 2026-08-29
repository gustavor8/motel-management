package management.motel.mapper;

import management.motel.dto.response.RentalResponse;
import management.motel.entity.Rental;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.math.BigDecimal;

@Mapper(componentModel = "spring", uses = {ConsumptionMapper.class})
public interface RentalMapper {

    @Mapping(target = "suiteId", source = "suite.id")
    @Mapping(target = "suiteNumber", source = "suite.number")
    @Mapping(target = "rentedByName", source = "rentedBy.name")
    @Mapping(target = "closedByName", source = "closedBy.name")
    @Mapping(target = "shiftId", source = "shift.id")
    @Mapping(target = "closingShiftId", source = "closingShift.id")
    @Mapping(target = "status", source = "status.code")
    @Mapping(target = "rentalType", source = "rentalType.code")
    @Mapping(target = "roomStayCost", ignore = true)
    @Mapping(target = "consumptionTotal", ignore = true)
    RentalResponse toResponse(Rental rental);

    @AfterMapping
    default void calculateCostComponents(Rental rental, @MappingTarget RentalResponse.RentalResponseBuilder responseBuilder) {
        BigDecimal total = rental.getTotalValue() != null ? rental.getTotalValue() : BigDecimal.ZERO;
        BigDecimal consumptionTotal = (rental.getConsumption() != null && rental.getConsumption().getTotalValue() != null)
                ? rental.getConsumption().getTotalValue()
                : BigDecimal.ZERO;
        BigDecimal roomStayCost = total.subtract(consumptionTotal);
        if (roomStayCost.compareTo(BigDecimal.ZERO) < 0) {
            roomStayCost = BigDecimal.ZERO;
        }

        responseBuilder.consumptionTotal(consumptionTotal);
        responseBuilder.roomStayCost(roomStayCost);
    }
}
