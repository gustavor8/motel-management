package management.motel.mapper;

import management.motel.dto.response.SuiteResponse;
import management.motel.entity.Suite;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SuiteMapper {
    @Mapping(target = "type", source = "type.code")
    @Mapping(target = "status", source = "status.code")
    SuiteResponse toResponse(Suite suite);
}
