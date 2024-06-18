package com.kevocodes.pnccontrollers.utils;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.kevocodes.pnccontrollers.domain.entities.Role;
import com.kevocodes.pnccontrollers.domain.entities.User;
import com.kevocodes.pnccontrollers.repositories.RoleRepository;
import com.kevocodes.pnccontrollers.repositories.UserRepository;
import java.util.Collections;
import jakarta.annotation.PostConstruct;

@Component
public class DataInitializer {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init(){
        // Crear el rol 'SUDO' si no existe
        Role sudoRole = roleRepository.findById("SUDO").orElseGet(() -> {
            Role newRole = new Role();
            newRole.setId("SUDO");
            newRole.setName("SUDO");
            roleRepository.save(newRole);
            return newRole;
        });

        // Verifica si existe algún usuario con el rol 'SUDO'
        boolean existsSudoUser = userRepository.findAll().stream()
                .anyMatch(user -> user.getRoles().stream()
                        .anyMatch(role -> role.getId().equals("SUDO")));

        if (!existsSudoUser) {
            // Crea el usuario 'Sudobisudo'
            User sysUser = new User();
            sysUser.setUsername("sudobisudo");
            sysUser.setEmail("sysadmin@test.com");
            sysUser.setPassword(passwordEncoder.encode("sudosysadmin"));
            sysUser.setRoles(Collections.singletonList(sudoRole));

            // Guarda el usuario nuevo
            userRepository.save(sysUser);
        }
    }
}
