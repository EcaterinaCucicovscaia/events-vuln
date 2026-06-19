package md.usm.events.web.api;

import lombok.RequiredArgsConstructor;
import md.usm.events.domain.Order;
import md.usm.events.service.OrderService;
import md.usm.events.web.dto.OrderDto;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderRestController {

    private final OrderService orderService;

    /**
     * УЯЗВИМО: REST-эндпоинт получения заказа не проверяет владение ресурсом
     * (CWE-639, BOLA, OWASP API Security Top 10:2023 — API1 / API3).
     * Любой пользователь, передав чужой id, получит чужой заказ.
     *
     * В защищённой версии: @PreAuthorize("@orderSecurity.isOwner(#id, authentication)")
     */
    @GetMapping("/{id}")
    public OrderDto get(@PathVariable Long id) {
        Order o = orderService.get(id);
        return OrderDto.from(o);
    }
}
