e changepackage com.zyndex.access;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class GatewaySecretFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = httpRequest.getRequestURI();
        if ("/actuator/health".equals(path) || "/actuator/info".equals(path) || "/api/health".equals(path) || "/api/access/check".equals(path)) {
            chain.doFilter(request, response);
            return;
        }

        String gatewaySecret = httpRequest.getHeader("X-Gateway-Secret");

        String expectedSecret = System.getenv("GATEWAY_SECRET") != null 
                ? System.getenv("GATEWAY_SECRET") 
                : "zyndex-gateway-secret-123";

        if (gatewaySecret == null || !java.security.MessageDigest.isEqual(
                expectedSecret.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                gatewaySecret.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
            httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"error\":\"Forbidden\",\"message\":\"Direct access bypass attempt rejected.\"}");
            return;
        }

        chain.doFilter(request, response);
    }
}
