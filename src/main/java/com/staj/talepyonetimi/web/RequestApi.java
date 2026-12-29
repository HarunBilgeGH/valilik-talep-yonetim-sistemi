package com.staj.talepyonetimi.web;

import com.staj.talepyonetimi.enums.*;
import com.staj.talepyonetimi.model.WorkRequest;
import com.staj.talepyonetimi.service.*;
import com.staj.talepyonetimi.service.AuthenticationService.Session;
import jakarta.servlet.http.HttpSession;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class RequestApi {
    private final SessionApi sessions;
    private final RequestService requests;
    private final DirectoryService directory;

    public RequestApi(SessionApi sessions, RequestService requests, DirectoryService directory) {
        this.sessions = sessions;
        this.requests = requests;
        this.directory = directory;
    }

    record Entry(String author, String text, String date) {}
    record Ticket(String number, String title, String description, String unit, String creator,
                  String technician, String category, String priority, RequestStatus status,
                  String label, String deadline, boolean overdue, List<Entry> comments, List<Entry> history) {
        Ticket(WorkRequest r) {
            this(r.getRequestNumber(), r.getTitle(), r.getDescription(), r.getDepartment().getName(),
                    r.getCreatedBy().getFullName(), r.getAssignedTo() == null ? "" : r.getAssignedTo().getFullName(),
                    r.getCategory().getDisplayName(), r.getPriority().getDisplayName(), r.getStatus(),
                    r.getStatus().getDisplayName(), r.getDeadline().toString(), r.isOverdue(),
                    r.getComments().stream().map(c -> new Entry(c.getAuthor().getFullName(),
                            c.getText(), c.getCreatedAt().toString())).toList(),
                    r.getStatusHistory().stream().map(h -> new Entry(h.getChangedBy().getFullName(),
                            h.getNewStatus().getDisplayName() + " " + Objects.toString(h.getExplanation(), ""),
                            h.getChangedAt().toString())).toList());
        }
    }
    record Option(String id, String name) {}
    record Notice(String id, String message, boolean read) {}
    record Dashboard(List<Ticket> tickets, List<RequestService.Technician> technicians,
                     List<Notice> notices, DirectoryService.Directory directory,
                     List<Option> categories, List<Option> priorities) {}

    @GetMapping("/dashboard")
    Dashboard dashboard(HttpSession http) {
        Session actor = sessions.current(http);
        return new Dashboard(requests.visibleRequests(actor).stream().map(Ticket::new).toList(),
                requests.technicians(actor), requests.inbox(actor).stream()
                .map(n -> new Notice(n.getId(), n.getMessage(), n.isRead())).toList(),
                actor.role() == Role.ADMIN ? directory.list(actor) : null,
                Arrays.stream(RequestCategory.values()).map(c -> new Option(c.name(), c.getDisplayName())).toList(),
                Arrays.stream(RequestPriority.values()).map(p -> new Option(p.name(), p.getDisplayName())).toList());
    }

    record Draft(String title, String description, RequestCategory category, RequestPriority priority) {}
    record Action(String number, String technician, RequestStatus status, String comment) {}
    record AccountChange(DirectoryService.Account account, String password) {}

    @PostMapping("/requests")
    void create(HttpSession http, @RequestBody Draft draft) {
        require(requests.createRequest(draft.title(), draft.description(), draft.category(),
                draft.priority(), sessions.current(http)) != null);
    }

    @PostMapping("/action")
    void update(HttpSession http, @RequestBody Action input) {
        Session actor = sessions.current(http);
        if (input.comment() != null) {
            require(requests.comment(input.number(), input.comment(), actor));
        } else if (input.technician() != null) {
            require(requests.assignRequest(input.number(), input.technician(), actor) != null);
        } else {
            require(requests.changeStatus(input.number(), input.status(), actor) != null);
        }
    }

    @PostMapping("/read/{id}")
    void read(HttpSession http, @PathVariable String id) {
        require(requests.markRead(id, sessions.current(http)));
    }

    @PostMapping("/units")
    void unit(HttpSession http, @RequestBody DirectoryService.Unit unit) {
        directory.saveUnit(sessions.current(http), unit);
    }

    @PostMapping("/accounts")
    void account(HttpSession http, @RequestBody AccountChange change) {
        directory.saveAccount(sessions.current(http), change.account(), change.password());
    }

    private void require(boolean ok) {
        if (!ok) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    void forbidden() {}

    @ExceptionHandler({IllegalArgumentException.class, NoSuchElementException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    void invalid() {}
}
