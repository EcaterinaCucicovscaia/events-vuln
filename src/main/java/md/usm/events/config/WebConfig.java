package md.usm.events.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import md.usm.events.service.AuthService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class WebConfig {

    @ModelAttribute("currentUser")
    public String currentUser(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        if (s == null) return null;
        Object v = s.getAttribute(AuthService.SESSION_USERNAME);
        return v == null ? null : v.toString();
    }

    @ModelAttribute("currentRole")
    public String currentRole(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        if (s == null) return null;
        Object v = s.getAttribute(AuthService.SESSION_ROLE);
        return v == null ? null : v.toString();
    }

    @ModelAttribute("currentUserId")
    public Long currentUserId(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        if (s == null) return null;
        Object v = s.getAttribute(AuthService.SESSION_USER_ID);
        return (v instanceof Long id) ? id : null;
    }
}
