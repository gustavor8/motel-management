package management.motel.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import management.motel.entity.Employee;
import management.motel.entity.Role;
import management.motel.enums.RoleEnum;
import management.motel.repository.EmployeeRepository;
import management.motel.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultAdminSeeder implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = roleRepository.findByName(RoleEnum.ADMIN.getCode())
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name(RoleEnum.ADMIN.getCode())
                                .description("System administrator with full access")
                                .build()
                ));

        Employee admin = employeeRepository.findByUsername("admin")
                .orElseGet(() -> Employee.builder()
                        .name("System Administrator")
                        .username("admin")
                        .active(true)
                        .roles(Set.of(adminRole))
                        .build());

        // Always ensure password matches 'admin123' encoded with active PasswordEncoder
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setActive(true);
        if (admin.getRoles() == null || admin.getRoles().isEmpty()) {
            admin.setRoles(Set.of(adminRole));
        }

        employeeRepository.save(admin);
        log.info("Default admin user ('admin' / 'admin123') verified and password updated using BCrypt.");
    }
}
