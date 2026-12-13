package be.pxl.pedisney_api.api;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import be.pxl.pedisney_api.service.impl.UserDetailsServiceImpl;

/**
 * Shared helpers for the {@code @WebMvcTest} tests of the controllers.
 *
 * <p>A {@code @WebMvcTest} only loads the controller layer. The service is therefore mocked, and the
 * {@link UserDetailsServiceImpl} (which normally queries the database) is mocked as well. In {@link #setUp()} we give
 * that mock one known user, so Basic Auth with {@link #EMAIL} and {@link #PASSWORD} works.
 */
public abstract class ControllerTestSupport {

    protected static final String EMAIL = "disneyrules@hotmail.com";
    protected static final String PASSWORD = "mylittlepony";

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected UserDetailsServiceImpl userDetailsService;

    @BeforeEach
    public void setUp() {
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(
                User.withUsername(EMAIL)
                        .password(new BCryptPasswordEncoder().encode(PASSWORD))
                        .roles("USER")
                        .build());
    }

    protected String basicAuth() {
        String credentials = EMAIL + ":" + PASSWORD;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }
}
