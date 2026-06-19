package md.usm.events.web.dto;

import md.usm.events.domain.Order;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderDto(
        Long id,
        Long userId,
        String username,
        Long eventId,
        String eventTitle,
        int quantity,
        BigDecimal total,
        String status,
        Instant createdAt
) {
    public static OrderDto from(Order o) {
        return new OrderDto(
                o.getId(),
                o.getUser().getId(),
                o.getUser().getUsername(),
                o.getEvent().getId(),
                o.getEvent().getTitle(),
                o.getQuantity(),
                o.getTotal(),
                o.getStatus().name(),
                o.getCreatedAt()
        );
    }
}
