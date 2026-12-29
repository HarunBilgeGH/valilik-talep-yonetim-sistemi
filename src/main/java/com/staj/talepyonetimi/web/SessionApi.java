package com.staj.talepyonetimi.web;

import com.staj.talepyonetimi.service.AuthenticationService;
import com.staj.talepyonetimi.service.AuthenticationService.Session;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class SessionApi {
    private final AuthenticationService auth;

    public SessionApi(AuthenticationService auth) {
        this.auth = auth;
    }

    record Credentials(String username, String password) {}
    record Profile(String name, String role) {
        Profile(Session session) {
            this(session.fullName(), session.role().name());
        }
    }

    @PostMapping("/login")
    Profile login(HttpServletRequest request, @RequestBody Credentials input) {
        Session session = auth.login(input.username(), input.password());
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        var previous = request.getSession(false);
        if (previous != null) {
            previous.invalidate();
        }
        request.getSession().setAttribute("actor", session);
        return new Profile(session);
    }

    @GetMapping("/me")
    Profile me(HttpSession http) {
        return new Profile(current(http));
    }

    Session current(HttpSession http) {
        if (http.getAttribute("actor") instanceof Session actor && auth.valid(actor)) {
            return actor;
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

    @PostMapping("/logout")
    void logout(HttpSession http) {
        current(http).close();
        http.invalidate();
    }
}
