package management.motel.mapper;

import management.motel.dto.response.ShiftResponse;
import management.motel.entity.Shift;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShiftMapper {
    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", source = "employee.name")
    @Mapping(target = "status", source = "status.code")
    ShiftResponse toResponse(Shift shift);
}
