package management.motel.service.role;

import lombok.RequiredArgsConstructor;
import management.motel.entity.Role;
import management.motel.exception.BusinessException;
import management.motel.exception.ResourceNotFoundException;
import management.motel.repository.RoleRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValidateRoleService {

    private final RoleRepository roleRepository;

    public Role getById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with ID: " + id));
    }

    public void validateNameUnique(String name) {
        if (roleRepository.existsByName(name.toUpperCase())) {
            throw new BusinessException("Role already exists with name: " + name);
        }
    }

    public void validateNameUniqueForUpdate(String currentName, String newName) {
        if (!currentName.equalsIgnoreCase(newName) && roleRepository.existsByName(newName.toUpperCase())) {
            throw new BusinessException("Role already exists with name: " + newName);
        }
    }
}
