package campus;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
class WriteAccess extends OncePerRequestFilter {
    private final String key;

    WriteAccess(@Value("${editor.key}") String key, Environment env) {
        if (env.matchesProfiles("prod") && key.length() < 20)
            throw new IllegalStateException("Set a strong MARKET_WRITE_KEY");
        this.key = key;
    }

    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws IOException, ServletException {
        response.setHeader("Content-Security-Policy", "default-src 'self'; frame-ancestors 'none'; base-uri 'none'");
        response.setHeader("Cache-Control", "no-store");
        if (!key.isBlank() && !request.getMethod().matches("GET|HEAD|OPTIONS") &&
                !("Bearer " + key).equals(request.getHeader("Authorization"))) {
            response.sendError(401);
            return;
        }
        chain.doFilter(request, response);
    }
}
