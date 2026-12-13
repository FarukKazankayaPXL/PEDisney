package be.pxl.pedisney_api.api;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import be.pxl.pedisney_api.domain.User;
import be.pxl.pedisney_api.repository.AppearanceRepository;
import be.pxl.pedisney_api.repository.UserRepository;

/**
 * Shared helpers for the REST API tests. The test classes are {@code @Transactional}:
 * after each test the database is rolled back automatically.
 */
public abstract class ApiTestSupport {

    protected static final String PASSWORD = "mylittlepony";

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected UserRepository userRepository;
    @Autowired
    protected AppearanceRepository appearanceRepository;
    @Autowired
    protected PasswordEncoder passwordEncoder;

    protected User createUser(String username, String email) {
        return userRepository.save(new User(username, email, passwordEncoder.encode(PASSWORD)));
    }

    protected String basicAuth(String email, String password) {
        String credentials = email + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    protected String basicAuth(String email) {
        return basicAuth(email, PASSWORD);
    }
}
