package com.ifet.feedback;

import com.ifet.feedback.model.User;
import com.ifet.feedback.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrap {

    @Bean
    CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.name}") String name,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.password}") String password) {

        return args -> {
            if (!userRepository.existsByEmail(email)) {
                User admin = new User();
                admin.setName(name);
                admin.setEmail(email);
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole("ADMIN");

                userRepository.save(admin);
                System.out.println("Admin account created successfully!");
            }
        };
    }
}