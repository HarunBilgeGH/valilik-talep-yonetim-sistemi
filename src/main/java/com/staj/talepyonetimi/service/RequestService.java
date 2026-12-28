package com.staj.talepyonetimi.service;

import java.time.LocalDateTime;
import com.staj.talepyonetimi.service.AuthenticationService.Session;
import java.util.List;
import com.staj.talepyonetimi.repository.UserRepository;

import com.staj.talepyonetimi.enums.RequestCategory;
import com.staj.talepyonetimi.enums.RequestPriority;
import com.staj.talepyonetimi.enums.RequestStatus;
import com.staj.talepyonetimi.model.User;
import com.staj.talepyonetimi.model.WorkRequest;
import com.staj.talepyonetimi.repository.RequestRepository;

import com.staj.talepyonetimi.model.Comment;
import com.staj.talepyonetimi.model.Notification;
import com.staj.talepyonetimi.enums.NotificationType;
import com.staj.talepyonetimi.repository.NotificationRepository;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class RequestService {
    private final NotificationRepository notifications;

    private final RequestRepository requestRepository;

    private final UserRepository users;

    public RequestService(RequestRepository requestRepository, UserRepository users,
                          NotificationRepository notifications) {
        this.notifications = notifications;
        this.requestRepository = requestRepository;
        this.users = users;
    }

    private User actor(Session session) {
        return session == null ? null : session.resolve(users);
    }

    private boolean canManage(User user, WorkRequest request) {
        return user.isAdmin() || (user.isManager()
                && request.belongsToDepartment(user.getDepartment().getId()));
    }

    private boolean assignedTechnician(User user, WorkRequest request) {
        return user.isTechnician() && request.isAssignedTo(user.getId())
                && request.belongsToDepartment(user.getDepartment().getId());
    }

    private boolean canRead(User user, WorkRequest request) {
        return switch (user.getRole()) {
            case ADMIN, UNIT_MANAGER -> canManage(user, request);
            case TECHNICIAN -> assignedTechnician(user, request);
            case PERSONNEL -> user.getId().equals(request.getCreatedBy().getId());
        };
    }

    public List<WorkRequest> visibleRequests(Session session) {
        User user = actor(session);
        if (user == null) {
            return List.of();
        }
        return requestRepository.findAll().stream().filter(r -> canRead(user, r)).toList();
    }

    public record Technician(String id, String name, String department) {}

    public List<Technician> technicians(Session session) {
        User user = actor(session);
        if (user == null || !(user.isAdmin() || user.isManager())) {
            return List.of();
        }
        return users.findAll().stream()
                .filter(AuthenticationService::eligible)
                .filter(User::isTechnician)
                .filter(t -> user.isAdmin() || t.getDepartment().hasSameId(user.getDepartment()))
                .map(t -> new Technician(t.getId(), t.getFullName(), t.getDepartment().getName()))
                .toList();
    }

    public WorkRequest createRequest(
            String title,
            String description,
            RequestCategory category,
            RequestPriority priority,
            Session session
    ) {
        User createdBy = actor(session);
        if (createdBy == null || !createdBy.isPersonnel()) {
            return null;
        }

        if (title == null
                || title.isBlank()
                || description == null
                || description.isBlank()
                || category == null
                || priority == null) {
            return null;
        }

        if (requestRepository.existsActiveRequestByTitleAndCreatedBy(
                title.trim(),
                createdBy.getId())) {
            return null;
        }

        WorkRequest request = new WorkRequest(
            requestRepository.nextNumber(),
            title.trim(),
            description.trim(),
            category,
            priority,
            createdBy,
            createdBy.getDepartment()
        );

        return requestRepository.save(request);
    }

    private boolean canAssign(RequestStatus status) {
        return status == RequestStatus.CREATED || status == RequestStatus.APPROVED
                || status == RequestStatus.ASSIGNED;
    }

    public WorkRequest assignRequest(String requestNumber, String technicianId, Session session) {
        User manager = actor(session);
        if (manager == null || requestNumber == null || technicianId == null) {
            return null;
        }
        WorkRequest request = requestRepository.findByRequestNumber(requestNumber).orElse(null);
        if (request == null || !canAssign(request.getStatus()) || !canManage(manager, request)) {
            return null;
        }
        User technician = users.findById(technicianId).orElse(null);
        if (!AuthenticationService.eligible(technician) || !technician.isTechnician()
                || !request.belongsToDepartment(technician.getDepartment().getId())) {
            return null;
        }
        request.assignTo(technician, manager, LocalDateTime.now());
        notifyUser(technician, request, NotificationType.REQUEST_ASSIGNED, "Size atandı");
        return requestRepository.save(request);
    }

    public WorkRequest changeStatus(String requestNumber, RequestStatus newStatus, Session session) {
        User changedBy = actor(session);
        if (changedBy == null || requestNumber == null) {
            return null;
        }
        WorkRequest request = requestRepository.findByRequestNumber(requestNumber).orElse(null);
        if (request == null || !canTransition(request.getStatus(), newStatus)) {
            return null;
        }
        boolean creatorCancel = newStatus == RequestStatus.CANCELLED
                && request.getStatus() == RequestStatus.CREATED && changedBy.isPersonnel()
                && canRead(changedBy, request);
        boolean technicianAction = newStatus != RequestStatus.CANCELLED
                && assignedTechnician(changedBy, request);
        if (!creatorCancel && !canManage(changedBy, request) && !technicianAction) {
            return null;
        }

        request.transitionTo(
            newStatus,
            changedBy,
            LocalDateTime.now()
        );

        notifyUser(request.getCreatedBy(), request, NotificationType.valueOf(switch (newStatus) {
            case IN_PROGRESS -> "REQUEST_STARTED";
            default -> "REQUEST_" + newStatus.name();
        }), newStatus.getDisplayName());
        return requestRepository.save(request);
    }

    private void notifyUser(User receiver, WorkRequest request, NotificationType type, String message) {
        notifications.save(new Notification(null, receiver, type,
                request.getRequestNumber() + " · " + message, LocalDateTime.now()));
    }

    public List<Notification> inbox(Session session) {
        User user = actor(session);
        return user == null ? List.of() : notifications.findByReceiverId(user.getId());
    }

    public boolean markRead(String id, Session session) {
        User user = actor(session);
        var notice = notifications.findById(id).orElse(null);
        if (user == null || notice == null || !notice.belongsTo(user.getId())) {
            return false;
        }
        notice.markAsRead();
        notifications.save(notice);
        return true;
    }

    public boolean comment(String number, String text, Session session) {
        User user = actor(session);
        WorkRequest request = requestRepository.findByRequestNumber(number).orElse(null);
        if (user == null || request == null || !canRead(user, request)
                || text == null || text.isBlank() || text.length() > 2000) {
            return false;
        }
        request.addComment(new Comment(null, text.strip(), user, LocalDateTime.now()));
        requestRepository.save(request);
        return true;
    }

    private boolean canTransition(
            RequestStatus currentStatus,
            RequestStatus newStatus
    ) {
        if (currentStatus == null || newStatus == null) {
            return false;
        }

        return switch (currentStatus) {
            case CREATED -> newStatus == RequestStatus.APPROVED
                    || newStatus == RequestStatus.REJECTED || newStatus == RequestStatus.CANCELLED;
            case APPROVED -> newStatus == RequestStatus.CANCELLED;
            case ASSIGNED ->
                newStatus == RequestStatus.IN_PROGRESS
                    || newStatus == RequestStatus.CANCELLED;

            case IN_PROGRESS ->
                newStatus == RequestStatus.WAITING_FOR_PART
                    || newStatus == RequestStatus.COMPLETED
                    || newStatus == RequestStatus.CANCELLED;

            case WAITING_FOR_PART ->
                newStatus == RequestStatus.IN_PROGRESS
                    || newStatus == RequestStatus.CANCELLED;

            default -> false;
        };
    }
    
}
