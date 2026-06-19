package md.usm.events.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String username;

    @Column(nullable = false, length = 120)
    private String email;

    /**
     * УЯЗВИМО: в учебной незащищённой версии хранится MD5-хеш пароля без соли.
     * Это намеренный дефект для демонстрации категории A07:2025
     * Identification and Authentication Failures и слабости CWE-916.
     * В защищённой версии заменяется на BCrypt с фактором 12.
     */
    @Column(name = "password_hash", nullable = false, length = 64)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.USER;

    @Column(name = "failed_logins", nullable = false)
    private int failedLogins = 0;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
