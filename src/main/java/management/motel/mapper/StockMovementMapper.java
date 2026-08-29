package management.motel.mapper;

import management.motel.dto.response.StockMovementResponse;
import management.motel.entity.StockMovement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StockMovementMapper {
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "type", source = "type.code")
    @Mapping(target = "employeeName", source = "employee.name")
    StockMovementResponse toResponse(StockMovement movement);
}
