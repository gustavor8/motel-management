package management.motel.mapper;

import management.motel.dto.response.EmployeeResponse;
import management.motel.entity.Employee;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {RoleMapper.class})
public interface EmployeeMapper {
    EmployeeResponse toResponse(Employee employee);
}
