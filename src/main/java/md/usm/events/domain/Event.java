package md.usm.events.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    /**
     * УЯЗВИМО: поле описания будет отрисовано в шаблоне через th:utext без экранирования.
     * Это позволяет stored XSS (CWE-79) — намеренный дефект для демонстрации A05:2025.
     */
    @Column(nullable = false, length = 5000)
    private String description;

    @Column(nullable = false, length = 80)
    private String city;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "tickets_total", nullable = false)
    private int ticketsTotal;

    @Column(name = "tickets_sold", nullable = false)
    private int ticketsSold = 0;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizer_id", nullable = false)
    private User organizer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status = EventStatus.PUBLISHED;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
