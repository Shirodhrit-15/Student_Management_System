package com.managertask.student_management.config;

import com.managertask.student_management.model.Users;
import com.managertask.student_management.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner loadSampleData(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return (args) -> {
            if (!userRepository.existsByUsername("admin")) {
                //creating a new object
                Users users = new Users();

                //saving values to the obeject
                users.setUsername("admin");
                users.setPassword(passwordEncoder.encode("admin@123"));
                users.setActive(true);

                //saving the object to the repository
                userRepository.save(users);
            }
        };
    }

}
