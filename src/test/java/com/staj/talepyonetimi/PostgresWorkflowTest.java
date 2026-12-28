package com.staj.talepyonetimi;

import com.staj.talepyonetimi.enums.*;
import com.staj.talepyonetimi.model.*;
import com.staj.talepyonetimi.repository.*;
import com.staj.talepyonetimi.seed.DataSeeder;
import com.staj.talepyonetimi.service.RequestService;
import com.staj.talepyonetimi.service.AuthenticationService;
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
            var auth = app.getBean(AuthenticationService.class);
            var manager = auth.login("yonetici", "1234");
            var creator = auth.login("personel", "1234");
            var worker = auth.login("teknisyen", "1234");
            assertNotEquals("1234", person.getPassword());
            var service = app.getBean(RequestService.class);
            number = service.createRequest(title, "Arıza", RequestCategory.PRINTER,
                    RequestPriority.HIGH, creator).getRequestNumber();
            assertNull(service.createRequest(title, "Tekrar", RequestCategory.PRINTER,
                    RequestPriority.HIGH, creator));
            assertNotNull(service.assignRequest(number, tech.getId(), manager));
            var request = service.changeStatus(number, RequestStatus.IN_PROGRESS, worker);
            request.addComment(new Comment(null, "İncelendi", tech, LocalDateTime.now()));
            app.getBean(RequestRepository.class).save(request);
            service.changeStatus(number, RequestStatus.COMPLETED, worker);
            notificationId = app.getBean(NotificationRepository.class).save(new Notification(
                    null, person, NotificationType.REQUEST_COMPLETED, title, LocalDateTime.now())).getId();
        }
        try (var app = open()) {
            app.getBean(DataSeeder.class).seed();
            var request = app.getBean(RequestRepository.class).findByRequestNumber(number).orElseThrow();
            assertTrue(request.isCompleted());
            assertEquals("teknisyen", request.getAssignedTo().getUsername());
            assertEquals(3, request.getStatusHistory().size());
            assertEquals("İncelendi", request.getComments().getFirst().getText());
            assertTrue(app.getBean(NotificationRepository.class)
                    .findUnreadByReceiverId(request.getCreatedBy().getId()).stream()
                    .anyMatch(n -> notificationId.equals(n.getId())));
            var next = app.getBean(RequestService.class).createRequest(title, "Yeni arıza",
                    RequestCategory.PRINTER, RequestPriority.HIGH, app.getBean(AuthenticationService.class).login("personel", "1234"));
            assertNotEquals(number, next.getRequestNumber());
        }
    }
}
