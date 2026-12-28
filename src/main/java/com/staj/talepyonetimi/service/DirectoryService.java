package com.staj.talepyonetimi.service;

import com.staj.talepyonetimi.enums.Role;
import com.staj.talepyonetimi.model.Department;
import com.staj.talepyonetimi.model.User;
import com.staj.talepyonetimi.repository.DepartmentRepository;
import com.staj.talepyonetimi.repository.UserRepository;
import com.staj.talepyonetimi.service.AuthenticationService.Session;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Transactional
public class DirectoryService {
    private final UserRepository users;
    private final DepartmentRepository departments;
    private final PasswordEncoder encoder;

    public DirectoryService(UserRepository users, DepartmentRepository departments, PasswordEncoder encoder) {
        this.users = users;
        this.departments = departments;
        this.encoder = encoder;
    }

    public record Account(String id, String username, String name, Role role, String departmentId, boolean active) {}
    public record Unit(String id, String name, boolean active) {}
    public record Directory(List<Account> accounts, List<Unit> units) {}

    private User admin(Session session) {
        User actor = session == null ? null : session.resolve(users);
        if (actor == null || !actor.isAdmin()) {
            throw new SecurityException("Yönetici erişimi gerekiyor.");
        }
        return actor;
    }

    public Directory list(Session session) {
        admin(session);
        return new Directory(users.findAll().stream().map(u -> new Account(u.getId(), u.getUsername(),
                u.getFullName(), u.getRole(), u.getDepartment().getId(), u.isActive())).toList(),
                departments.findAll().stream().map(d -> new Unit(d.getId(), d.getName(), d.isActive())).toList());
    }

    private String required(String value) {
        if (value == null || value.isBlank() || value.length() > 120) {
            throw new IllegalArgumentException("Ad 1-120 karakter olmalı.");
        }
        return value.strip();
    }

    public void saveUnit(Session session, Unit input) {
        admin(session);
        String name = required(input.name());
        Department unit = input.id() == null ? new Department()
                : departments.findById(input.id()).orElseThrow();
        if (!name.equalsIgnoreCase(unit.getName()) && departments.existsByName(name)) {
            throw new IllegalArgumentException("Birim zaten var.");
        }
        unit.setName(name);
        unit.setActive(input.active());
        departments.save(unit);
    }

    public void saveAccount(Session session, Account input, String password) {
        User actor = admin(session);
        String name = required(input.name());
        Department unit = departments.findById(required(input.departmentId())).orElseThrow();
        if (input.role() == null || (input.active() && !unit.isActive())) {
            throw new IllegalArgumentException("Rol veya birim geçersiz.");
        }
        boolean create = input.id() == null;
        String username = required(input.username());
        if (create && users.existsByUsername(username)) {
            throw new IllegalArgumentException("Kullanıcı adı kullanımda.");
        }
        User user = create ? new User(null, username, null, name, input.role(), unit, input.active())
                : users.findById(input.id()).orElseThrow();
        if (actor.getId().equals(user.getId()) && (!input.active() || input.role() != Role.ADMIN)) {
            throw new IllegalArgumentException("Kendi yönetici erişiminizi kaldıramazsınız.");
        }
        if (create || (password != null && !password.isEmpty())) {
            if (password == null || password.isBlank() || password.length() < 10
                    || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalArgumentException("Parola en az 10 karakter ve en fazla 72 bayt olmalı.");
            }
            user.setPassword(encoder.encode(password));
        }
        user.setFullName(name);
        user.setRole(input.role());
        user.setDepartment(unit);
        user.setActive(input.active());
        users.save(user);
    }
}
