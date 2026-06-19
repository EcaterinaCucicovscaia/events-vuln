package md.usm.events.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import md.usm.events.domain.Role;
import md.usm.events.domain.User;
import md.usm.events.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    public static final String SESSION_USER_ID = "userId";
    public static final String SESSION_USERNAME = "username";
    public static final String SESSION_ROLE = "role";

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    @Transactional
    public User register(String username, String email, String rawPassword) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Имя пользователя уже занято");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email уже зарегистрирован");
        }
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setPasswordHash(passwordHasher.hash(rawPassword));
        u.setRole(Role.USER);
        return userRepository.save(u);
    }

    /**
     * УЯЗВИМО: нет ограничений на количество неудачных попыток входа,
     * нет задержек, нет блокировок (CWE-307, OWASP A07:2025).
     * Идентификатор сессии не пересоздаётся после успешной аутентификации
     * (CWE-384 Session Fixation).
     */
    @Transactional
    public Optional<User> login(String username, String rawPassword, HttpSession session) {
        log.info("LOGIN attempt: username='{}', password length={}", username,
                rawPassword == null ? -1 : rawPassword.length());
        Optional<User> opt = userRepository.findByUsername(username);
        if (opt.isEmpty()) {
            log.warn("LOGIN failed: user '{}' not found", username);
            return Optional.empty();
        }
        User u = opt.get();
        String expected = u.getPasswordHash();
        String actual = passwordHasher.hash(rawPassword);
        log.info("LOGIN '{}' stored_hash={}, computed_hash={}, match={}",
                username, expected, actual, expected.equals(actual));
        if (expected.equals(actual)) {
            session.setAttribute(SESSION_USER_ID, u.getId());
            session.setAttribute(SESSION_USERNAME, u.getUsername());
            session.setAttribute(SESSION_ROLE, u.getRole().name());
            log.info("LOGIN success for '{}', sessionId={}", username, session.getId());
            return opt;
        }
        u.setFailedLogins(u.getFailedLogins() + 1);
        userRepository.save(u);
        return Optional.empty();
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }

    public Long currentUserId(HttpSession session) {
        Object v = session.getAttribute(SESSION_USER_ID);
        return (v instanceof Long id) ? id : null;
    }
}
