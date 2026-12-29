package com.staj.talepyonetimi.service;

import com.staj.talepyonetimi.config.MemoryConfiguration;
import com.staj.talepyonetimi.seed.DataSeeder;
import org.junit.jupiter.api.AfterEach;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import com.staj.talepyonetimi.enums.RequestCategory;
import com.staj.talepyonetimi.enums.RequestPriority;
import com.staj.talepyonetimi.enums.RequestStatus;
import com.staj.talepyonetimi.model.User;
import com.staj.talepyonetimi.model.Department;
import com.staj.talepyonetimi.enums.Role;
import com.staj.talepyonetimi.repository.UserRepository;
import com.staj.talepyonetimi.service.AuthenticationService.Session;
import com.staj.talepyonetimi.model.WorkRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationWorkflowTest {
    private AnnotationConfigApplicationContext context;
    private AuthenticationService auth;
    private UserRepository users;
    private String techId;
    private Session personnel;
    private Session technician;
    private Session manager;
    private RequestService requests;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext(MemoryConfiguration.class);
        context.getBean(DataSeeder.class).seed();
        users = context.getBean(UserRepository.class);
        techId = account("teknisyen").getId();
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
        assertEquals(Role.ADMIN, auth.login("admin", "1234").role());
    }

    @Test
    void restoredSessionStillChecksAccountAccess() throws Exception {
        var bytes = new ByteArrayOutputStream();
        try (var output = new ObjectOutputStream(bytes)) {
            output.writeObject(personnel);
        }
        Session restored;
        try (var input = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            restored = (Session) input.readObject();
        }
        assertEquals(personnel.fullName(), restored.fullName());
        assertEquals(Role.PERSONNEL, restored.role());
        assertTrue(auth.valid(restored));
        User user = account("personel");
        user.setActive(false);
        users.save(user);
        assertFalse(auth.valid(restored));
    }

    @Test
    void wrongPasswordAndMissingUserCannotLogin() {
        assertNull(auth.login("personel", "wrong"));
        assertNull(auth.login("missing", "1234"));
        assertNull(auth.login(null, "1234"));
    }

    @Test
    void inactiveUserCannotLogin() {
        account("personel").setActive(false);
        assertNull(auth.login("personel", "1234"));
    }

    @Test
    void requestCanBeCreatedAssignedStartedAndCompleted() {
        WorkRequest request = createRequest("Yazıcı arızası");
        assertNotNull(request.getId());
        assertEquals(RequestStatus.CREATED, request.getStatus());
        assertEquals(1, requests.visibleRequests(personnel).size());
        assertNotNull(requests.assignRequest(request.getRequestNumber(), techId, manager));
        assertEquals(1, requests.visibleRequests(technician).size());
        assertNotNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, technician));
        assertNotNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.COMPLETED, technician));
        assertTrue(request.isTerminal());
        assertNotNull(request.getCompletedAt());
        assertEquals(3, request.getStatusHistory().size());
        assertNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, manager));
    }

    @Test
    void duplicateActiveTitleIsRejectedButCompletedTitleCanBeReused() {
        WorkRequest request = createRequest("Yazıcı arızası");
        assertNull(requests.createRequest("  Yazıcı arızası  ", "Açıklama", RequestCategory.PRINTER,
                RequestPriority.HIGH, personnel));
        requests.assignRequest(request.getRequestNumber(), techId, manager);
        requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, technician);
        requests.changeStatus(request.getRequestNumber(), RequestStatus.COMPLETED, technician);
        assertNotNull(createRequest("Yazıcı arızası"));
    }

    @Test
    void personnelCannotAssignOrChangeStatus() {
        WorkRequest request = createRequest("Yazıcı arızası");
        assertNull(requests.assignRequest(request.getRequestNumber(), techId, personnel));
        requests.assignRequest(request.getRequestNumber(), techId, manager);
        assertNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, personnel));
        assertEquals(RequestStatus.ASSIGNED, request.getStatus());
    }

    @Test
    void assignedRequestCannotSkipDirectlyToCompleted() {
        WorkRequest request = createRequest("Yazıcı arızası");
        requests.assignRequest(request.getRequestNumber(), techId, manager);
        assertNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.COMPLETED, technician));
        assertEquals(RequestStatus.ASSIGNED, request.getStatus());
    }

    @Test
    void waitingForPartCanResume() {
        WorkRequest request = createRequest("Yazıcı arızası");
        requests.assignRequest(request.getRequestNumber(), techId, manager);
        requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, technician);
        assertNotNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.WAITING_FOR_PART, technician));
        assertNotNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, technician));
    }

    @Test
    void blankTitleAndInactiveCreatorAreRejected() {
        assertNull(requests.createRequest(" ", "Açıklama", RequestCategory.PRINTER,
                RequestPriority.HIGH, personnel));
        account("personel").setActive(false);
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
        assertEquals(2, requests.visibleRequests(personnel).size());
    }

    private User account(String name) {
        return users.findByUsername(name).orElseThrow();
    }

    @Test
    void foreignManagerCannotListAssignOrChangeEvenWithKnownNumber() {
        var other = new Department("D-2", "İdari İşler", true);
        account("yonetici").setDepartment(other);
        var request = createRequest("Ağ");
        String number = request.getRequestNumber();
        assertTrue(requests.visibleRequests(manager).isEmpty());
        assertTrue(requests.technicians(manager).isEmpty());
        assertNull(requests.assignRequest(number, techId, manager));

        var admin = auth.login("admin", "1234");
        assertEquals(1, requests.visibleRequests(admin).size());
        assertNotNull(requests.assignRequest(number, techId, admin));
        assertNull(requests.changeStatus(number, RequestStatus.IN_PROGRESS, manager));
        assertEquals(RequestStatus.ASSIGNED, request.getStatus());
    }

    @Test
    void closedOrRevokedSessionsLoseAccess() {
        var request = createRequest("Ağ");
        manager.close();
        assertTrue(requests.visibleRequests(manager).isEmpty());
        assertNull(requests.assignRequest(request.getRequestNumber(), techId, manager));
        account("personel").setActive(false);
        assertTrue(requests.visibleRequests(personnel).isEmpty());
        assertTrue(requests.visibleRequests(null).isEmpty());
    }

    @Test
    void technicianCannotSeeUnassignedWorkOrKeepAccessAfterRoleChange() {
        var request = createRequest("Ağ");
        assertTrue(requests.visibleRequests(technician).isEmpty());
        assertTrue(requests.technicians(personnel).isEmpty());
        assertNotNull(requests.assignRequest(request.getRequestNumber(), techId, manager));
        account("teknisyen").setRole(Role.ADMIN);
        assertTrue(requests.visibleRequests(technician).isEmpty());
        assertNull(requests.changeStatus(request.getRequestNumber(), RequestStatus.IN_PROGRESS, technician));
    }

    @Test
    void adminCreatesAndDisablesAccounts() {
        var directory = context.getBean(DirectoryService.class);
        assertThrows(SecurityException.class, () -> directory.list(manager));
        var admin = auth.login("admin", "1234");
        directory.saveUnit(admin, new DirectoryService.Unit(null, "Yazı İşleri", true));
        var unit = directory.list(admin).units().getLast();
        var input = new DirectoryService.Account(null, "yeni", "Ada", Role.PERSONNEL, unit.id(), true);
        String password = java.util.UUID.randomUUID().toString();
        directory.saveAccount(admin, input, password);
        var session = auth.login("yeni", password);
        assertNotNull(session);
        directory.saveUnit(admin, new DirectoryService.Unit(unit.id(), unit.name(), false));
        assertNull(auth.login("yeni", password));
        assertTrue(requests.visibleRequests(session).isEmpty());
    }

    @Test
    void managerDecidesAndCannotResetWorkInProgress() {
        String number = createRequest("Onay").getRequestNumber();
        assertNull(requests.changeStatus(number, RequestStatus.APPROVED, personnel));
        assertNotNull(requests.changeStatus(number, RequestStatus.APPROVED, manager));
        requests.assignRequest(number, techId, manager);
        requests.changeStatus(number, RequestStatus.IN_PROGRESS, technician);
        assertNull(requests.assignRequest(number, techId, manager));
        assertNull(requests.changeStatus(number, RequestStatus.CANCELLED, technician));
    }

    @Test
    void rejectionAndWithdrawalAreFinal() {
        String rejected = createRequest("Ret").getRequestNumber();
        assertNotNull(requests.changeStatus(rejected, RequestStatus.REJECTED, manager));
        assertNull(requests.assignRequest(rejected, techId, manager));
        String withdrawn = createRequest("İptal").getRequestNumber();
        assertNotNull(requests.changeStatus(withdrawn, RequestStatus.CANCELLED, personnel));
        assertNull(requests.changeStatus(withdrawn, RequestStatus.APPROVED, manager));
    }

    @Test
    void commentsAndNoticesRespectOwnership() {
        var request = createRequest("Yorum");
        String number = request.getRequestNumber();
        assertFalse(requests.comment(number, "Gizli", technician));
        requests.assignRequest(number, techId, manager);
        assertTrue(requests.comment(number, "Kontrol edildi", technician));
        assertEquals(1, request.getComments().size());
        String id = requests.inbox(technician).getFirst().getId();
        assertFalse(requests.markRead(id, personnel));
        assertTrue(requests.markRead(id, technician));
        assertTrue(requests.inbox(technician).getFirst().isRead());
    }

    private WorkRequest createRequest(String title) {
        return requests.createRequest(title, "Yazıcı çıktı vermiyor", RequestCategory.PRINTER,
                RequestPriority.HIGH, personnel);
    }
}
