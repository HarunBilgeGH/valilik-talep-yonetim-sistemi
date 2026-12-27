package com.staj.talepyonetimi.config;

import com.staj.talepyonetimi.repository.DepartmentRepository;
import com.staj.talepyonetimi.repository.RequestRepository;
import com.staj.talepyonetimi.repository.UserRepository;
import com.staj.talepyonetimi.repository.memory.InMemoryDepartmentRepository;
import com.staj.talepyonetimi.repository.memory.InMemoryRequestRepository;
import com.staj.talepyonetimi.repository.memory.InMemoryUserRepository;
import com.staj.talepyonetimi.seed.DataSeeder;
import com.staj.talepyonetimi.service.AuthenticationService;
import com.staj.talepyonetimi.service.RequestService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import({AuthenticationService.class, RequestService.class})
public class MemoryConfiguration {
    @Bean
    DepartmentRepository departments() {
        return new InMemoryDepartmentRepository();
    }

    @Bean
    UserRepository users() {
        return new InMemoryUserRepository();
    }

    @Bean
    RequestRepository requests() {
        return new InMemoryRequestRepository();
    }

    @Bean(initMethod = "seed")
    DataSeeder demoData(DepartmentRepository departments, UserRepository users) {
        return new DataSeeder(departments, users);
    }
}
