package management.motel.service.role;

import lombok.RequiredArgsConstructor;
import management.motel.dto.request.RoleRequest;
import management.motel.dto.response.RoleResponse;
import management.motel.entity.Role;
import management.motel.mapper.RoleMapper;
import management.motel.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;
    private final ValidateRoleService validateRoleService;

    @Transactional(readOnly = true)
    public List<RoleResponse> findAll() {
        return roleMapper.toResponseList(roleRepository.findAll());
    }

    @Transactional(readOnly = true)
    public RoleResponse findById(Long id) {
        Role role = validateRoleService.getById(id);
        return roleMapper.toResponse(role);
    }

    @Transactional
    public RoleResponse create(RoleRequest request) {
        validateRoleService.validateNameUnique(request.getName());

        Role role = Role.builder()
                .name(request.getName().toUpperCase())
                .description(request.getDescription())
                .build();

        return roleMapper.toResponse(roleRepository.save(role));
    }

    @Transactional
    public RoleResponse update(Long id, RoleRequest request) {
        Role role = validateRoleService.getById(id);
        validateRoleService.validateNameUniqueForUpdate(role.getName(), request.getName());

        role.setName(request.getName().toUpperCase());
        role.setDescription(request.getDescription());

        return roleMapper.toResponse(roleRepository.save(role));
    }

    @Transactional
    public void delete(Long id) {
        validateRoleService.getById(id);
        roleRepository.deleteById(id);
    }
}
