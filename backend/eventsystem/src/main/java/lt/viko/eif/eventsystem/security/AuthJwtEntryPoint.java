package lt.viko.eif.eventsystem.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
public class AuthJwtEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public AuthJwtEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException

    ) throws IOException {
        System.out.println("401 PATH: " + request.getRequestURI());
        System.out.println("401 METHOD: " + request.getMethod());
        System.out.println("401 REASON: " + authException.getMessage());

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(
                response.getOutputStream(),
                Map.of("message", "Unauthorized: authentication required")
        );
    }
}
