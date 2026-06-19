package md.usm.events.config;

import lombok.RequiredArgsConstructor;
import md.usm.events.domain.Event;
import md.usm.events.domain.EventStatus;
import md.usm.events.domain.Role;
import md.usm.events.domain.User;
import md.usm.events.repository.EventRepository;
import md.usm.events.repository.UserRepository;
import md.usm.events.service.PasswordHasher;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final PasswordHasher passwordHasher;

    @Bean
    public ApplicationRunner seed() {
        return args -> {
            if (userRepository.count() > 0) return;

            User alice = newUser("alice", "alice@example.md", "alice123", Role.USER);
            User bob = newUser("bob", "bob@example.md", "bob123", Role.USER);
            User org = newUser("organizer", "org@example.md", "org123", Role.ORGANIZER);
            User admin = newUser("admin", "admin@example.md", "admin", Role.ADMIN);
            userRepository.save(alice);
            userRepository.save(bob);
            User savedOrg = userRepository.save(org);
            userRepository.save(admin);

            eventRepository.save(makeEvent("Концерт ZDOB ŞI ZDUB",
                    "Большой осенний концерт легендарной молдавской группы. Программа: новые песни и классика.",
                    "Chișinău", LocalDateTime.now().plusDays(20),
                    new BigDecimal("450.00"), 500, savedOrg));
            eventRepository.save(makeEvent("Tech Meetup: Spring Security 6",
                    "Митап для разработчиков: безопасность веб-приложений на Spring Boot 3.x.",
                    "Chișinău", LocalDateTime.now().plusDays(7),
                    new BigDecimal("0.00"), 80, savedOrg));
            eventRepository.save(makeEvent("Фестиваль вина Wine Fest",
                    "Гастрономический фестиваль молдавских виноделов. Дегустации и мастер-классы.",
                    "Cricova", LocalDateTime.now().plusDays(45),
                    new BigDecimal("250.00"), 1000, savedOrg));
            eventRepository.save(makeEvent("Theater: Hamlet",
                    "Постановка Национального театра имени Михая Эминеску.",
                    "Chișinău", LocalDateTime.now().plusDays(14),
                    new BigDecimal("180.00"), 200, savedOrg));
        };
    }

    private User newUser(String username, String email, String pass, Role role) {
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setPasswordHash(passwordHasher.hash(pass));
        u.setRole(role);
        return u;
    }

    private Event makeEvent(String title, String desc, String city,
                            LocalDateTime startsAt, BigDecimal price, int total, User organizer) {
        Event e = new Event();
        e.setTitle(title);
        e.setDescription(desc);
        e.setCity(city);
        e.setStartsAt(startsAt);
        e.setPrice(price);
        e.setTicketsTotal(total);
        e.setTicketsSold(0);
        e.setOrganizer(organizer);
        e.setStatus(EventStatus.PUBLISHED);
        return e;
    }
}
