package nl.spotifyclone.backend.controller;

import java.util.Locale;
import jakarta.servlet.http.HttpServletRequest;
import nl.spotifyclone.backend.model.AppUser;
import nl.spotifyclone.backend.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "${app.frontend-origin}", allowCredentials = "true")
public class AuthController {
    private final AppUserRepository users;
    private final String frontendOrigin;
    private final Pbkdf2PasswordEncoder passwords =
            Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    private final String dummyHash = passwords.encode("TimingCheck123");

    public AuthController(AppUserRepository users,
                          @Value("${app.frontend-origin}") String frontendOrigin) {
        this.users = users;
        this.frontendOrigin = frontendOrigin;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody Registration input, HttpServletRequest request) {
        checkOrigin(request);
        String email = normalizeEmail(input.email());
        if (input.username() == null || input.username().isBlank() || input.username().strip().length() > 80) {
            throw error(HttpStatus.BAD_REQUEST, "Vul een gebruikersnaam van maximaal 80 tekens in.");
        }
        String password = input.password();
        if (password == null || password.length() < 8 || password.length() > 256
                || !password.matches("(?s).*[A-Z].*") || !password.matches("(?s).*[0-9].*")) {
            throw error(HttpStatus.BAD_REQUEST, "Gebruik 8 tot 256 tekens met minstens één hoofdletter en één cijfer.");
        }
        try {
            AppUser user = users.saveAndFlush(new AppUser(input.username().strip(), email, passwords.encode(password)));
            return startSession(user, request);
        } catch (DataIntegrityViolationException exception) {
            throw error(HttpStatus.CONFLICT, "Dit e-mailadres is al geregistreerd.");
        }
    }

    @PostMapping("/login")
    public UserResponse login(@RequestBody Login input, HttpServletRequest request) {
        checkOrigin(request);
        String email = normalizeEmail(input.email());
        if (input.password() == null || input.password().length() > 256) {
            throw error(HttpStatus.UNAUTHORIZED, "E-mailadres of wachtwoord is onjuist.");
        }
        AppUser user = users.findByEmail(email).orElse(null);
        boolean matches = passwords.matches(input.password(), user == null ? dummyHash : user.getPasswordHash());
        if (user == null || !matches) {
            throw error(HttpStatus.UNAUTHORIZED, "E-mailadres of wachtwoord is onjuist.");
        }
        return startSession(user, request);
    }

    @GetMapping("/me")
    public UserResponse me(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long id)) {
            throw error(HttpStatus.UNAUTHORIZED, "Log in om je account te bekijken.");
        }
        return response(users.findById(id).orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "Log opnieuw in.")));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        checkOrigin(request);
        var session = request.getSession(false);
        if (session != null) session.invalidate();
    }

    private UserResponse startSession(AppUser user, HttpServletRequest request) {
        var previous = request.getSession(false);
        if (previous != null) previous.invalidate();
        request.getSession(true).setAttribute("userId", user.getId());
        return response(user);
    }

    private void checkOrigin(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin != null && !origin.equals(frontendOrigin)) {
            throw error(HttpStatus.FORBIDDEN, "Deze website heeft geen toegang.");
        }
    }

    private String normalizeEmail(String email) {
        if (email == null || email.strip().length() > 254
                || !email.strip().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw error(HttpStatus.BAD_REQUEST, "Vul een geldig e-mailadres in.");
        }
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private UserResponse response(AppUser user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail());
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    public record Registration(String username, String email, String password) {}
    public record Login(String email, String password) {}
    public record UserResponse(Long id, String username, String email) {}
}
