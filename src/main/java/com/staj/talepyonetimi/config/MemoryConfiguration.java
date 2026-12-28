package com.staj.talepyonetimi.config;

import com.staj.talepyonetimi.repository.DepartmentRepository;
import com.staj.talepyonetimi.repository.RequestRepository;
import com.staj.talepyonetimi.repository.UserRepository;
import com.staj.talepyonetimi.repository.memory.InMemoryDepartmentRepository;
import com.staj.talepyonetimi.repository.memory.InMemoryRequestRepository;
import com.staj.talepyonetimi.repository.memory.InMemoryUserRepository;
import com.staj.talepyonetimi.repository.NotificationRepository;
import com.staj.talepyonetimi.repository.memory.InMemoryNotificationRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Profile("!postgres")
@Import(ServiceConfiguration.class)
public class MemoryConfiguration {
    @Bean
    NotificationRepository notifications() {
        return new InMemoryNotificationRepository();
    }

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

}
