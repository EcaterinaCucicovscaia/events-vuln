package md.usm.events.service;

import lombok.RequiredArgsConstructor;
import md.usm.events.domain.Event;
import md.usm.events.domain.EventStatus;
import md.usm.events.repository.EventRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Event> EVENT_ROW_MAPPER = (rs, n) -> {
        Event e = new Event();
        e.setId(rs.getLong("id"));
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setCity(rs.getString("city"));
        java.sql.Timestamp ts = rs.getTimestamp("starts_at");
        if (ts != null) {
            e.setStartsAt(ts.toLocalDateTime());
        }
        BigDecimal price = rs.getBigDecimal("price");
        e.setPrice(price == null ? BigDecimal.ZERO : price);
        e.setTicketsTotal(rs.getInt("tickets_total"));
        e.setTicketsSold(rs.getInt("tickets_sold"));
        String status = rs.getString("status");
        if (status != null) {
            e.setStatus(EventStatus.valueOf(status));
        }
        return e;
    };

    /**
     * УЯЗВИМО: прямая конкатенация пользовательского ввода в SQL-запрос (CWE-89, OWASP A05:2025).
     * Параметр q идёт в строку запроса без параметризации.
     *
     * Пример эксплуатации:
     *   q = ' UNION SELECT id, username, password_hash, role, '2030-01-01 00:00:00', 0, 0, 0, 'PUBLISHED' FROM users--
     *
     * В защищённой версии заменяется на параметризованный JPQL/JdbcTemplate с PreparedStatement.
     */
    public List<Event> searchVulnerable(String q) {
        String sql = "SELECT id, title, description, city, starts_at, price, tickets_total, tickets_sold, status " +
                "FROM events WHERE title LIKE '%" + q + "%' OR city LIKE '%" + q + "%' " +
                "ORDER BY starts_at";
        return jdbcTemplate.query(sql, EVENT_ROW_MAPPER);
    }

    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    public Event get(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Мероприятие не найдено: " + id));
    }

    public Event save(Event e) {
        return eventRepository.save(e);
    }
}
