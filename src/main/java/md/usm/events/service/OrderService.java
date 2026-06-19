package md.usm.events.service;

import lombok.RequiredArgsConstructor;
import md.usm.events.domain.Event;
import md.usm.events.domain.Order;
import md.usm.events.domain.OrderStatus;
import md.usm.events.domain.User;
import md.usm.events.repository.EventRepository;
import md.usm.events.repository.OrderRepository;
import md.usm.events.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    @Transactional
    public Order purchase(Long userId, Long eventId, int quantity, BigDecimal pricePerTicketFromClient) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Мероприятие не найдено"));
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным");
        }

        /*
         * УЯЗВИМО: цена принимается от клиента и используется без перепроверки против event.price.
         * Tampering — категория T в STRIDE, OWASP A04:2025 / A08:2025.
         * В защищённой версии цена пересчитывается на сервере и параметр клиента игнорируется.
         */
        BigDecimal unit = pricePerTicketFromClient != null ? pricePerTicketFromClient : event.getPrice();
        BigDecimal total = unit.multiply(BigDecimal.valueOf(quantity));

        event.setTicketsSold(event.getTicketsSold() + quantity);
        eventRepository.save(event);

        Order order = new Order();
        order.setUser(user);
        order.setEvent(event);
        order.setQuantity(quantity);
        order.setTotal(total);
        order.setStatus(OrderStatus.PAID);
        return orderRepository.save(order);
    }

    public List<Order> findByUser(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Order get(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Заказ не найден: " + id));
    }
}
