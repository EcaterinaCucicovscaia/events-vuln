package md.usm.events.web;

import lombok.RequiredArgsConstructor;
import md.usm.events.domain.Event;
import md.usm.events.domain.EventStatus;
import md.usm.events.domain.User;
import md.usm.events.repository.UserRepository;
import md.usm.events.service.EventService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private final UserRepository userRepository;

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        if (q != null && !q.isBlank()) {
            // УЯЗВИМО: вызывается метод с прямой конкатенацией SQL.
            model.addAttribute("events", eventService.searchVulnerable(q));
            model.addAttribute("query", q);
        } else {
            model.addAttribute("events", eventService.findAll());
            model.addAttribute("query", "");
        }
        return "events/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.get(id));
        return "events/view";
    }

    @GetMapping("/new")
    public String newForm(HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        return "events/edit";
    }

    @PostMapping("/new")
    public String create(@RequestParam String title,
                         @RequestParam String description,
                         @RequestParam String city,
                         @RequestParam String startsAt,
                         @RequestParam BigDecimal price,
                         @RequestParam int ticketsTotal,
                         HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        User organizer = userRepository.findById(userId).orElseThrow();
        Event e = new Event();
        e.setTitle(title);
        // УЯЗВИМО: описание сохраняется как есть, без HTML-санитайзера. В шаблоне рендерится через th:utext (CWE-79).
        e.setDescription(description);
        e.setCity(city);
        e.setStartsAt(LocalDateTime.parse(startsAt, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        e.setPrice(price);
        e.setTicketsTotal(ticketsTotal);
        e.setTicketsSold(0);
        e.setOrganizer(organizer);
        e.setStatus(EventStatus.PUBLISHED);
        eventService.save(e);
        return "redirect:/events/" + e.getId();
    }
}
