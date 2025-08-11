package com.ibardo.spring_shop.data;

import com.ibardo.spring_shop.model.User;
import com.ibardo.spring_shop.model.Role;
import com.ibardo.spring_shop.repository.RoleRepository;
import com.ibardo.spring_shop.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.NonNull;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

@Transactional
@Component
public class DataInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void onApplicationEvent(@NonNull ApplicationReadyEvent event) {

        Set<String> defaultRoles = Set.of("ROLE_ADMIN", "ROLE_USER");
       createDefaultUserIfNotExist();
        createDefaultRoleIfNotExist(defaultRoles);
       createDefaultAdminIfNotExist();
    }

    private void createDefaultUserIfNotExist() {
Role userRole = roleRepository.findByName("ROLE_USER").get();

        for (int i = 1; i<=5; i++) {
            String defaultEmail =  "user" + i + "@email.com";
            if (userRepository.existsByEmail(defaultEmail)) {
                continue;
            }
            User user = new User();
            user.setFirstName("The User");
            user.setLastName("User" + i);
            user.setEmail(defaultEmail);
            user.setPassword(passwordEncoder.encode("123456"));
            user.setRoles(Set.of(userRole));
            userRepository.save(user);
            System.out.println("Default vet user" + i + " created!");
        }
    }


    private void createDefaultAdminIfNotExist() {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").get();


        for (int i = 1; i<=2; i++) {
            String defaultEmail =  "admin" + i + "@email.com";
            if (userRepository.existsByEmail(defaultEmail)) {
                continue;
            }
            User user = new User();
            user.setFirstName("Admin");
            user.setLastName("Admin" + i);
            user.setEmail(defaultEmail);
            user.setPassword(passwordEncoder.encode("123456"));
          user.setRoles(Set.of(adminRole));
            userRepository.save(user);
            System.out.println("Default admin user" + i + " created!");
        }
    }




    private void createDefaultRoleIfNotExist(Set<String> roles) {
        roles.stream()
                .filter(role -> roleRepository.findByName(role).isEmpty())
                .map(roleName -> {
                    Role role = new Role();
                    role.setName(roleName);
                    return role;
                })
                .forEach(roleRepository::save);
    }

}
