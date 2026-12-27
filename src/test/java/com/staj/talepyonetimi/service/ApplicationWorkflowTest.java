package com.staj.talepyonetimi.service;

import com.staj.talepyonetimi.config.MemoryConfiguration;
import com.staj.talepyonetimi.seed.DataSeeder;
import org.junit.jupiter.api.AfterEach;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import com.staj.talepyonetimi.enums.RequestCategory;
import com.staj.talepyonetimi.enums.RequestPriority;
import com.staj.talepyonetimi.enums.RequestStatus;
import com.staj.talepyonetimi.model.User;
import com.staj.talepyonetimi.model.WorkRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationWorkflowTest {
    private AnnotationConfigApplicationContext context;
    private AuthenticationService auth;
    private User personnel;
    private User technician;
    private User manager;
    private RequestService requests;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext(MemoryConfiguration.class);
        context.getBean(DataSeeder.class).seed();
        auth = context.getBean(AuthenticationService.class);
        requests = context.getBean(RequestService.class);
        personnel = auth.login("personel", "1234");
        technician = auth.login("teknisyen", "1234");
        manager = auth.login("yonetici", "1234");
    }

    @AfterEach
    void closeContext() {
        context.close();
    }

    @Test
    void demoAccountsCanLogin() {
        assertNotNull(personnel);
        assertNotNull(technician);
        assertNotNull(manager);
        assertTrue(auth.login("admin", "1234").isAdmin());
    }

    @Test
    void wrongPasswordAndMissingUserCannotLogin() {
        assertNull(auth.login("personel", "wrong"));
        assertNull(auth.login("missing", "1234"));
        assertNull(auth.login(null, "1234"));
    }

    @Test
    void inactiveUserCannotLogin() {
        personnel.setActive(false);
        assertNull(auth.login("personel", "1234"));
    }

    @Test
    void requestCanBeCreatedAssignedStartedAndCompleted() {
        WorkRequest request = createRequest("Yazıcı arızası");
        assertNotNull(request.getId());
        assertEquals(RequestStatus.CREATED, request.getStatus());
        assertEquals(1, requests.findByCreator(personnel.getId()).size());
        assertNotNull(requests.assignRequest(request.getRequestNumber(), technician, manager));
        assertEquals(1, requests.findByTechnician(technician.getId()).size());
        assertNotNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, technician));
        assertNotNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.COMPLETED, technician));
        assertTrue(request.isTerminal());
        assertNotNull(request.getCompletedAt());
        assertEquals(2, request.getStatusHistory().size());
        assertNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, manager));
    }

    @Test
    void duplicateActiveTitleIsRejectedButCompletedTitleCanBeReused() {
        WorkRequest request = createRequest("Yazıcı arızası");
        assertNull(requests.createRequest("  Yazıcı arızası  ", "Açıklama", RequestCategory.PRINTER,
                RequestPriority.HIGH, personnel));
        requests.assignRequest(request.getRequestNumber(), technician, manager);
        requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, technician);
        requests.changeStatus(request.getRequestNumber(), RequestStatus.COMPLETED, technician);
        assertNotNull(createRequest("Yazıcı arızası"));
    }

    @Test
    void personnelCannotAssignOrChangeStatus() {
        WorkRequest request = createRequest("Yazıcı arızası");
        assertNull(requests.assignRequest(request.getRequestNumber(), technician, personnel));
        requests.assignRequest(request.getRequestNumber(), technician, manager);
        assertNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, personnel));
        assertEquals(RequestStatus.ASSIGNED, request.getStatus());
    }

    @Test
    void assignedRequestCannotSkipDirectlyToCompleted() {
        WorkRequest request = createRequest("Yazıcı arızası");
        requests.assignRequest(request.getRequestNumber(), technician, manager);
        assertNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.COMPLETED, technician));
        assertEquals(RequestStatus.ASSIGNED, request.getStatus());
    }

    @Test
    void waitingForPartCanResume() {
        WorkRequest request = createRequest("Yazıcı arızası");
        requests.assignRequest(request.getRequestNumber(), technician, manager);
        requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, technician);
        assertNotNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.WAITING_FOR_PART, technician));
        assertNotNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, technician));
    }

    @Test
    void blankTitleAndInactiveCreatorAreRejected() {
        assertNull(requests.createRequest(" ", "Açıklama", RequestCategory.PRINTER,
                RequestPriority.HIGH, personnel));
        personnel.setActive(false);
        assertNull(requests.createRequest("Başlık", "Açıklama", RequestCategory.PRINTER,
                RequestPriority.HIGH, personnel));
    }

    @Test
    void requestsHaveDistinctNumbersAndPriorityDeadline() {
        WorkRequest first = createRequest("İlk talep");
        WorkRequest second = createRequest("İkinci talep");
        assertNotEquals(first.getId(), second.getId());
        assertNotEquals(first.getRequestNumber(), second.getRequestNumber());
        assertEquals(first.getCreatedAt().plus(RequestPriority.HIGH.getDuration()), first.getDeadline());
        assertEquals(2, requests.findAll().size());
    }

    private WorkRequest createRequest(String title) {
        return requests.createRequest(title, "Yazıcı çıktı vermiyor", RequestCategory.PRINTER,
                RequestPriority.HIGH, personnel);
    }
}
