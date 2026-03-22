package com.egorov.springdatatasks;

import com.egorov.springdatatasks.entity.User;
import com.egorov.springdatatasks.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@RequiredArgsConstructor
public class SpringDataTasksApplication  implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public static void main(String[] args) {
        SpringApplication.run(SpringDataTasksApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // Создаем пользователей если их нет
        if (userRepository.count() == 0) {
            // Админ
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("password123"));
            admin.setRole("SUPER_ADMIN");
            admin.setEnabled(true);
            admin.setAccountNonLocked(true);
            userRepository.save(admin);

            // Модератор
            User moderator = new User();
            moderator.setUsername("moderator");
            moderator.setEmail("moderator@example.com");
            moderator.setPassword(passwordEncoder.encode("password123"));
            moderator.setRole("MODERATOR");
            moderator.setEnabled(true);
            moderator.setAccountNonLocked(true);
            userRepository.save(moderator);

            // Обычный пользователь
            User user = new User();
            user.setUsername("user");
            user.setEmail("user@example.com");
            user.setPassword(passwordEncoder.encode("password123"));
            user.setRole("USER");
            user.setEnabled(true);
            user.setAccountNonLocked(true);
            userRepository.save(user);

            System.out.println("✅ Users created successfully!");
        }
    }
}

