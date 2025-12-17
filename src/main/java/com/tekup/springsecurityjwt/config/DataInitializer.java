package com.tekup.springsecurityjwt.config;

import com.tekup.springsecurityjwt.entities.ERole;
import com.tekup.springsecurityjwt.entities.Role;
import com.tekup.springsecurityjwt.entities.User;
import com.tekup.springsecurityjwt.repositories.RoleRepository;
import com.tekup.springsecurityjwt.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Initialize roles if they don't exist
        initializeRoles();

        // Create default admin user if no users exist
        if (userRepository.count() == 0) {
            createDefaultAdmin();
        }
    }

    private void initializeRoles() {
        // Check and create ROLE_USER
        if (roleRepository.findByName(ERole.ROLE_USER).isEmpty()) {
            Role userRole = new Role();
            userRole.setName(ERole.ROLE_USER);
            roleRepository.save(userRole);
            System.out.println("Role ROLE_USER created successfully!");
        }

        // Check and create ROLE_MODERATOR
        if (roleRepository.findByName(ERole.ROLE_MODERATOR).isEmpty()) {
            Role modRole = new Role();
            modRole.setName(ERole.ROLE_MODERATOR);
            roleRepository.save(modRole);
            System.out.println("Role ROLE_MODERATOR created successfully!");
        }

        // Check and create ROLE_ADMIN
        if (roleRepository.findByName(ERole.ROLE_ADMIN).isEmpty()) {
            Role adminRole = new Role();
            adminRole.setName(ERole.ROLE_ADMIN);
            roleRepository.save(adminRole);
            System.out.println("Role ROLE_ADMIN created successfully!");
        }
    }

    private void createDefaultAdmin() {
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin123"));

        // Assign all roles to admin user
        Set<Role> roles = new HashSet<>();
        Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                .orElseThrow(() -> new RuntimeException("Error: Admin Role is not found."));
        Role modRole = roleRepository.findByName(ERole.ROLE_MODERATOR)
                .orElseThrow(() -> new RuntimeException("Error: Moderator Role is not found."));
        Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("Error: User Role is not found."));

        roles.add(adminRole);
        roles.add(modRole);
        roles.add(userRole);

        admin.setRoles(roles);
        userRepository.save(admin);

        System.out.println("=========================================");
        System.out.println("Default Admin User Created Successfully!");
        System.out.println("Username: admin");
        System.out.println("Password: admin123");
        System.out.println("Email: admin@example.com");
        System.out.println("Roles: ADMIN, MODERATOR, USER");
        System.out.println("=========================================");
    }
}

