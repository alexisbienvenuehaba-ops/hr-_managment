package com.example.rh_managment.config;

import com.example.rh_managment.entity.RoleEntity;
import com.example.rh_managment.entity.UserEntity;
import com.example.rh_managment.entity.UserRoleEntity;
import com.example.rh_managment.repository.RoleRepository;
import com.example.rh_managment.repository.UserRepository;
import com.example.rh_managment.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final String SUPER_ADMIN_ROLE = "SUPER_ADMIN";

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.superadmin.username}")
    private String superAdminUsername;

    @Value("${app.superadmin.password}")
    private String superAdminPassword;

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Le role SUPER_ADMIN (cree s'il n'existe pas)
        RoleEntity role = roleRepository.findByNameRoleIgnoreCase(SUPER_ADMIN_ROLE)
                .orElseGet(() -> {
                    RoleEntity r = new RoleEntity();
                    r.setNameRole(SUPER_ADMIN_ROLE);
                    r.setDescriptionRole("Full access to the system");
                    return roleRepository.save(r);
                });

        // 2. Si le compte existe deja, on ne fait rien
        if (userRepository.existsByUsernameUserIgnoreCase(superAdminUsername)) {
            return;
        }

        // 3. Le compte super admin
        UserEntity user = new UserEntity();
        user.setUsernameUser(superAdminUsername.trim());
        user.setPasswordHashUser(passwordEncoder.encode(superAdminPassword));
        user.setActiveUser(true);
        user.setPasswordChangeRequiredUser(false);
        user = userRepository.save(user);

        // 4. On lui donne le role SUPER_ADMIN
        UserRoleEntity link = new UserRoleEntity();
        link.setUser(user);
        link.setRole(role);
        userRoleRepository.save(link);

        log.info("Super admin account '{}' created", user.getUsernameUser());
    }
}