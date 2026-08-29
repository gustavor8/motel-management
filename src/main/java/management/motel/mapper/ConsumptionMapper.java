package management.motel.mapper;

import management.motel.dto.response.ConsumptionResponse;
import management.motel.entity.Consumption;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ConsumptionItemMapper.class})
public interface ConsumptionMapper {
    ConsumptionResponse toResponse(Consumption consumption);
}
