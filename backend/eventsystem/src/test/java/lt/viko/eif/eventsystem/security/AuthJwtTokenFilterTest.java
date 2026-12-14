package lt.viko.eif.eventsystem.security;

import jakarta.servlet.FilterChain;
import lt.viko.eif.eventsystem.service.CustomUserDetailsService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthJwtTokenFilterTest {

    @Mock private JwtUtil jwtUtil;
    @Mock private CustomUserDetailsService userDetailsService;
    @Mock private FilterChain chain;

    private AuthJwtTokenFilter filter;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        filter = new AuthJwtTokenFilter(jwtUtil, userDetailsService);
        response = new MockHttpServletResponse();
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldSkipTokenCheckForAuthEndpoints() throws Exception {
        MockHttpServletRequest request = request("/api/auth/signin", "Bearer some-token");

        filter.doFilter(request, response, chain);

        verifyNoInteractions(jwtUtil, userDetailsService);
        verify(chain).doFilter(request, response);
    }

    @Test
    void shouldSkipTokenCheckForEventsList() throws Exception {
        MockHttpServletRequest request = request("/api/events", "Bearer some-token");

        filter.doFilter(request, response, chain);

        verifyNoInteractions(jwtUtil, userDetailsService);
        verify(chain).doFilter(request, response);
    }

    @Test
    void shouldSkipTokenCheckForEventDetails() throws Exception {
        MockHttpServletRequest request = request("/api/events/123", "Bearer some-token");

        filter.doFilter(request, response, chain);

        verifyNoInteractions(jwtUtil, userDetailsService);
        verify(chain).doFilter(request, response);
    }

    @Test
    void shouldAuthenticateUserWithValidToken() throws Exception {
        MockHttpServletRequest request = request("/api/reservation", "Bearer good-token");
        when(jwtUtil.validateJwtToken("good-token")).thenReturn(true);
        when(jwtUtil.getUserFromToken("good-token")).thenReturn("admin");
        when(userDetailsService.loadUserByUsername("admin"))
                .thenReturn(new User("admin", "pwd", List.of()));

        filter.doFilter(request, response, chain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.getName()).isEqualTo("admin");
        verify(chain).doFilter(request, response);
    }

    @Test
    void shouldNotAuthenticateWithInvalidToken() throws Exception {
        MockHttpServletRequest request = request("/api/reservation", "Bearer bad-token");
        when(jwtUtil.validateJwtToken("bad-token")).thenReturn(false);

        filter.doFilter(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(userDetailsService);
        verify(chain).doFilter(request, response);
    }

    @Test
    void shouldNotAuthenticateWithoutAuthorizationHeader() throws Exception {
        MockHttpServletRequest request = request("/api/reservation", null);

        filter.doFilter(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(jwtUtil, userDetailsService);
        verify(chain).doFilter(request, response);
    }

    @Test
    void shouldIgnoreNonBearerAuthorizationHeader() throws Exception {
        MockHttpServletRequest request = request("/api/reservation", "Basic YWRtaW46MTIzNA==");

        filter.doFilter(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(jwtUtil, userDetailsService);
        verify(chain).doFilter(request, response);
    }

    @Test
    void shouldContinueChainWhenUserFromTokenNoLongerExists() throws Exception {
        MockHttpServletRequest request = request("/api/reservation", "Bearer token");
        when(jwtUtil.validateJwtToken("token")).thenReturn(true);
        when(jwtUtil.getUserFromToken("token")).thenReturn("deleted");
        when(userDetailsService.loadUserByUsername("deleted"))
                .thenThrow(new UsernameNotFoundException("not found"));

        filter.doFilter(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain).doFilter(request, response);
    }

    private MockHttpServletRequest request(String path, String authorization) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
        request.setServletPath(path);
        if (authorization != null) {
            request.addHeader("Authorization", authorization);
        }
        return request;
    }
}
