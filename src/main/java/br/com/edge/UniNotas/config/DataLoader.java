package br.com.edge.UniNotas.config;

import br.com.edge.UniNotas.database.model.RolesEntity;
import br.com.edge.UniNotas.database.model.UserEntity;
import br.com.edge.UniNotas.database.repository.RolesRepository;
import br.com.edge.UniNotas.database.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final RolesRepository rolesRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        RolesEntity adminRole = rolesRepository.findByName("ADMIN")
                .orElseGet(() -> rolesRepository.save(
                        RolesEntity.builder().id(1).name("ADMIN").build()
                ));

        rolesRepository.findByName("ALUNO")
                .orElseGet(() -> rolesRepository.save(
                        RolesEntity.builder().id(2).name("ALUNO").build()
                ));

        UserEntity admin = userRepository.findByEmail("admin@uninotas.com");
        if (admin == null) {
            Set<RolesEntity> roles = new HashSet<>();
            roles.add(adminRole);

            admin = UserEntity.builder()
                    .email("admin@uninotas.com")
                    .password(passwordEncoder.encode("admin123"))
                    .roles(roles)
                    .build();

            userRepository.save(admin);
        } else if (admin.getPassword() == null || admin.getPassword().isBlank()) {
            admin.setPassword(passwordEncoder.encode("admin123"));
            userRepository.save(admin);
        }
    }
}
