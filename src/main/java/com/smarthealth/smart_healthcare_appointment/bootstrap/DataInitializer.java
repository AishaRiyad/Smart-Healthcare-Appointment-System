package com.smarthealth.smart_healthcare_appointment.bootstrap;


import com.smarthealth.smart_healthcare_appointment.model.Role;
import com.smarthealth.smart_healthcare_appointment.model.User;
import com.smarthealth.smart_healthcare_appointment.repository.RoleRepository;
import com.smarthealth.smart_healthcare_appointment.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        logger.info("Starting data initialization...");

        Role adminRole = createRoleIfNotExists("ROLE_ADMIN");
        Role doctorRole = createRoleIfNotExists("ROLE_DOCTOR");
        Role patientRole = createRoleIfNotExists("ROLE_PATIENT");

        createAdminUserIfNotExists(adminRole);

        logger.info("Data initialization finished.");
    }


    private Role createRoleIfNotExists(String roleName) {
        Optional<Role> existingRole = roleRepository.findByName(roleName);

        if (existingRole.isPresent()) {
            logger.info("Role '{}' already exists, skipping creation.", roleName);
            return existingRole.get();
        }

        Role role = new Role();
        role.setName(roleName);

        Role saved = roleRepository.save(role);
        logger.info("Created role '{}'", roleName);
        return saved;
    }

    private void createAdminUserIfNotExists(Role adminRole) {
        String adminUsername = "admin";

        if (userRepository.existsByUsername(adminUsername)) {
            logger.info("Admin user already exists, skipping creation.");
            return;
        }

        User admin = new User();
        admin.setUsername(adminUsername);
        admin.setEmail("aisha@smarthealth.com");
        admin.setFullName("System Administrator");
        admin.setPassword(passwordEncoder.encode("aisha12345"));

        Set<Role> roles = new HashSet<>();
        roles.add(adminRole);
        admin.setRoles(roles);

        userRepository.save(admin);
        logger.info("Created default admin user with username '{}'", adminUsername);
    }

}
