package com.staj.talepyonetimi.config;

import com.staj.talepyonetimi.repository.DepartmentRepository;
import com.staj.talepyonetimi.repository.UserRepository;
import com.staj.talepyonetimi.seed.DataSeeder;
import com.staj.talepyonetimi.service.AuthenticationService;
import com.staj.talepyonetimi.service.RequestService;
import com.staj.talepyonetimi.service.DirectoryService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration(proxyBeanMethods = false)
@Import({AuthenticationService.class, RequestService.class, DirectoryService.class})
public class ServiceConfiguration {
    @Bean
    PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    DataSeeder demoData(DepartmentRepository departments, UserRepository users, PasswordEncoder encoder) {
        return new DataSeeder(departments, users, encoder);
    }
}
