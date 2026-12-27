package com.staj.talepyonetimi;

import com.staj.talepyonetimi.enums.*;
import com.staj.talepyonetimi.model.*;
import com.staj.talepyonetimi.repository.*;
import com.staj.talepyonetimi.seed.DataSeeder;
import com.staj.talepyonetimi.service.RequestService;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "TALEP_TEST_URL", matches = "jdbc:postgresql:.*")
class PostgresWorkflowTest {
    private ConfigurableApplicationContext open() {
        return new SpringApplicationBuilder(Main.class).profiles("postgres")
                .run("--talep.console.enabled=false",
                     "--spring.datasource.url=" + System.getenv("TALEP_TEST_URL"));
    }

    @Test
    void survivesRestartAndContinuesNumbering() {
        String title = "Yazıcı " + UUID.randomUUID();
        String number;
        String notificationId;
        try (var app = open()) {
            app.getBean(DataSeeder.class).seed();
            var users = app.getBean(UserRepository.class);
            var person = users.findByUsername("personel").orElseThrow();
            var tech = users.findByUsername("teknisyen").orElseThrow();
            var manager = users.findByUsername("yonetici").orElseThrow();
            assertNotEquals("1234", person.getPassword());
            var service = app.getBean(RequestService.class);
            number = service.createRequest(title, "Arıza", RequestCategory.PRINTER,
                    RequestPriority.HIGH, person).getRequestNumber();
            assertNull(service.createRequest(title, "Tekrar", RequestCategory.PRINTER,
                    RequestPriority.HIGH, person));
            assertNotNull(service.assignRequest(number, tech, manager));
            var request = service.changeStatus(number, RequestStatus.IN_PROGRESS, tech);
            request.addComment(new Comment(null, "İncelendi", tech, LocalDateTime.now()));
            app.getBean(RequestRepository.class).save(request);
            service.changeStatus(number, RequestStatus.COMPLETED, tech);
            notificationId = app.getBean(NotificationRepository.class).save(new Notification(
                    null, person, NotificationType.REQUEST_COMPLETED, title, LocalDateTime.now())).getId();
        }
        try (var app = open()) {
            app.getBean(DataSeeder.class).seed();
            var request = app.getBean(RequestRepository.class).findByRequestNumber(number).orElseThrow();
            assertTrue(request.isCompleted());
            assertEquals("teknisyen", request.getAssignedTo().getUsername());
            assertEquals(2, request.getStatusHistory().size());
            assertEquals("İncelendi", request.getComments().getFirst().getText());
            assertTrue(app.getBean(NotificationRepository.class)
                    .findUnreadByReceiverId(request.getCreatedBy().getId()).stream()
                    .anyMatch(n -> notificationId.equals(n.getId())));
            var next = app.getBean(RequestService.class).createRequest(title, "Yeni arıza",
                    RequestCategory.PRINTER, RequestPriority.HIGH, request.getCreatedBy());
            assertNotEquals(number, next.getRequestNumber());
        }
    }
}
