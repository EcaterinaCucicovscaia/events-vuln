package md.usm.events.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import md.usm.events.service.AuthService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * Минимальный фильтр аутентификации без Spring Security — намеренно учебный.
 *
 * УЯЗВИМО: проверяет только наличие userId в сессии для нескольких URI.
 * Не реализует CSRF-защиту (CWE-352, OWASP A01:2025) для POST-запросов,
 * не контролирует владение ресурсом (CWE-639, BOLA по OWASP API Top 10).
 *
 * В защищённой версии заменяется на Spring Security 6.x с включённой
 * CSRF-защитой, Method Security и явной проверкой owner-прав на ресурс.
 */
@Component
public class AuthFilter extends OncePerRequestFilter {

    private static final Set<String> PUBLIC_PREFIXES = Set.of(
            "/", "/login", "/register", "/events", "/css", "/js", "/img",
            "/h2-console", "/actuator", "/error", "/favicon.ico"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        boolean isPublic = PUBLIC_PREFIXES.stream().anyMatch(p ->
                p.equals("/") ? path.equals("/") : path.startsWith(p)
        );
        // Доступ к деталям мероприятия и API заказов — публичен в учебной версии (намеренно).
        if (isPublic) {
            chain.doFilter(request, response);
            return;
        }
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(AuthService.SESSION_USER_ID) == null) {
            response.sendRedirect("/login");
            return;
        }
        chain.doFilter(request, response);
    }
}
