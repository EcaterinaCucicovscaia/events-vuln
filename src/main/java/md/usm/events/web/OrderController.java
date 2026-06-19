package md.usm.events.web;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import md.usm.events.domain.Order;
import md.usm.events.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public String list(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";
        model.addAttribute("orders", orderService.findByUser(userId));
        return "orders/list";
    }

    @PostMapping("/buy")
    public String buy(@RequestParam Long eventId,
                      @RequestParam int quantity,
                      @RequestParam(required = false) BigDecimal price,
                      HttpSession session,
                      Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";
        try {
            Order o = orderService.purchase(userId, eventId, quantity, price);
            return "redirect:/orders/" + o.getId();
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            return "redirect:/events/" + eventId;
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        // УЯЗВИМО: нет проверки, что заказ принадлежит текущему пользователю (CWE-639, BOLA, OWASP A01:2025).
        // Любой авторизованный пользователь может увидеть любой заказ перебором id.
        model.addAttribute("order", orderService.get(id));
        return "orders/view";
    }
}
