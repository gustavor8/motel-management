package management.motel.mapper;

import management.motel.dto.response.ConsumptionItemResponse;
import management.motel.entity.ConsumptionItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ConsumptionItemMapper {
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "subtotal", expression = "java(item.getUnitPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())))")
    ConsumptionItemResponse toResponse(ConsumptionItem item);
}
