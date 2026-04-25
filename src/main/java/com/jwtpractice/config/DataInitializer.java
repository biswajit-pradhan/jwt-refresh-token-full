package com.jwtpractice.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.jwtpractice.entity.TestItem;
import com.jwtpractice.entity.UserInfo;
import com.jwtpractice.repo.TestItemRepository;
import com.jwtpractice.repo.UserInfoRepository;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedData(UserInfoRepository userInfoRepository, TestItemRepository testItemRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (userInfoRepository.findByUserEmail("admin@gmail.com").isEmpty()) {
                userInfoRepository.save(UserInfo.builder().userEmail("admin@gmail.com").userName("Admin")
                        .userPassword(passwordEncoder.encode("admin123")).userRoles("ROLE_ADMIN").build());
            }

            if (userInfoRepository.findByUserEmail("user@gmail.com").isEmpty()) {
                userInfoRepository.save(UserInfo.builder().userEmail("user@gmail.com").userName("Demo User")
                        .userPassword(passwordEncoder.encode("user123")).userRoles("ROLE_USER").build());
            }

            if (testItemRepository.count() == 0) {
                testItemRepository.save(TestItem.builder().name("first-item").build());
            }
        };
    }
}
