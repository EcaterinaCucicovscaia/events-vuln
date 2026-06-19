package md.usm.events.web;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import md.usm.events.domain.User;
import md.usm.events.repository.UserRepository;
import md.usm.events.service.PasswordHasher;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    @GetMapping
    public String view(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";
        userRepository.findById(userId).ifPresent(u -> model.addAttribute("user", u));
        return "profile/view";
    }

    /**
     * УЯЗВИМО: эндпоинт смены пароля принимает POST без CSRF-токена (CWE-352, OWASP A01:2025).
     * Атакующий может разместить на стороннем сайте автоотправляемую форму, которая в браузере
     * жертвы выполнит POST в эту точку с её сессионной cookie и поменяет пароль.
     * В защищённой версии Spring Security включает CSRF-защиту по умолчанию.
     */
    @PostMapping("/password")
    public String changePassword(@RequestParam("newPassword") String newPassword,
                                 HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";
        User u = userRepository.findById(userId).orElseThrow();
        u.setPasswordHash(passwordHasher.hash(newPassword));
        userRepository.save(u);
        model.addAttribute("user", u);
        model.addAttribute("info", "Пароль изменён");
        return "profile/view";
    }
}
