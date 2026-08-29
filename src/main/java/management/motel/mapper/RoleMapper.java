package management.motel.mapper;

import management.motel.dto.response.RoleResponse;
import management.motel.entity.Role;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    RoleResponse toResponse(Role role);
    List<RoleResponse> toResponseList(List<Role> roles);
    Set<RoleResponse> toResponseSet(Set<Role> roles);
}
