package be.pxl.pedisney_api.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import be.pxl.pedisney_api.domain.User;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class UserApiTest extends ApiTestSupport {

    private static final String EMAIL = "disneyrules@hotmail.com";

    // ---------- POST /users ----------

    @Test
    public void registerUser_validRequest_returnsCreatedAndStoresEncodedPassword() throws Exception {
        // Arrange
        String requestBody = """
            {"username": "disneyfan1", "email": "disneyrules@hotmail.com", "password": "mylittlepony"}
            """;

        // Act
        ResultActions result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("disneyfan1"))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.userId").isNumber())
                .andExpect(jsonPath("$.password").doesNotExist());
        User saved = userRepository.findByEmail(EMAIL).get();
        assertTrue(passwordEncoder.matches("mylittlepony", saved.getPassword()));
    }

    @Test
    public void registerUser_invalidEmail_returnsBadRequest() throws Exception {
        // Arrange
        String requestBody = "{\"username\": \"fan\", \"email\": \"not-an-email\", \"password\": \"secret\"}";

        // Act
        ResultActions result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0]").exists());
    }

    @Test
    public void registerUser_missingFields_returnsBadRequest() throws Exception {
        // Arrange
        String requestBody = "{}";

        // Act
        ResultActions result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest());
    }

    @Test
    public void registerUser_emailAlreadyInUse_returnsBadRequest() throws Exception {
        // Arrange
        createUser("first", EMAIL);
        String requestBody = "{\"username\": \"second\", \"email\": \"" + EMAIL + "\", \"password\": \"secret\"}";

        // Act
        ResultActions result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest());
    }

    // ---------- PUT /users/{id} ----------

    @Test
    public void updateUser_newPassword_passwordIsStoredEncoded() throws Exception {
        // Arrange
        User user = createUser("disneyfan1", EMAIL);
        String authorization = basicAuth(EMAIL);
        String requestBody = "{\"password\": \"changed\"}";

        // Act
        ResultActions result = mockMvc.perform(put("/users/" + user.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.userId").value(user.getId()));
        User saved = userRepository.findByEmail(EMAIL).get();
        assertTrue(passwordEncoder.matches("changed", saved.getPassword()));
        assertFalse(passwordEncoder.matches(PASSWORD, saved.getPassword()));
    }

    @Test
    public void updateUser_newEmail_emailIsChanged() throws Exception {
        // Arrange
        User user = createUser("disneyfan1", EMAIL);
        String authorization = basicAuth(EMAIL);
        String requestBody = "{\"email\": \"new@mail.com\"}";

        // Act
        ResultActions result = mockMvc.perform(put("/users/" + user.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@mail.com"));
        assertEquals("new@mail.com", userRepository.findById(user.getId()).get().getEmail());
    }

    @Test
    public void updateUser_anotherUsersAccount_returnsForbidden() throws Exception {
        // Arrange
        createUser("disneyfan1", EMAIL);
        User other = createUser("other", "other@mail.com");
        String authorization = basicAuth(EMAIL);
        String requestBody = "{\"password\": \"hacked\"}";

        // Act
        ResultActions result = mockMvc.perform(put("/users/" + other.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isForbidden());
        assertTrue(passwordEncoder.matches(PASSWORD, userRepository.findById(other.getId()).get().getPassword()));
    }

    @Test
    public void updateUser_noFields_returnsBadRequest() throws Exception {
        // Arrange
        User user = createUser("disneyfan1", EMAIL);
        String authorization = basicAuth(EMAIL);
        String requestBody = "{}";

        // Act
        ResultActions result = mockMvc.perform(put("/users/" + user.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest());
    }

    @Test
    public void updateUser_invalidEmail_returnsBadRequest() throws Exception {
        // Arrange
        User user = createUser("disneyfan1", EMAIL);
        String authorization = basicAuth(EMAIL);
        String requestBody = "{\"email\": \"not-an-email\"}";

        // Act
        ResultActions result = mockMvc.perform(put("/users/" + user.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest());
    }

    @Test
    public void updateUser_emptyPassword_returnsBadRequest() throws Exception {
        // Arrange
        User user = createUser("disneyfan1", EMAIL);
        String authorization = basicAuth(EMAIL);
        String requestBody = "{\"password\": \"\"}";

        // Act
        ResultActions result = mockMvc.perform(put("/users/" + user.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest());
    }

    @Test
    public void updateUser_noAuthentication_returnsUnauthorized() throws Exception {
        // Arrange
        User user = createUser("disneyfan1", EMAIL);
        String requestBody = "{\"password\": \"changed\"}";

        // Act
        ResultActions result = mockMvc.perform(put("/users/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void updateUser_wrongPassword_returnsUnauthorized() throws Exception {
        // Arrange
        User user = createUser("disneyfan1", EMAIL);
        String authorization = basicAuth(EMAIL, "wrong");
        String requestBody = "{\"password\": \"changed\"}";

        // Act
        ResultActions result = mockMvc.perform(put("/users/" + user.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isUnauthorized());
    }

    // ---------- GET /users/stats ----------

    @Test
    public void getUserStatistics_noAppearances_returnsZeroStatistics() throws Exception {
        // Arrange
        createUser("disneyfan1", EMAIL);
        String authorization = basicAuth(EMAIL);

        // Act
        ResultActions result = mockMvc.perform(get("/users/stats").header(HttpHeaders.AUTHORIZATION, authorization));

        // Assert
        result
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDisneyFiguresSpotted").value(0))
                .andExpect(jsonPath("$.uniqueSpottings").value(0))
                .andExpect(jsonPath("$.averageTimeBetweenSpottings").isEmpty())
                .andExpect(jsonPath("$.mostFoundFgures").isEmpty());
    }

    @Test
    public void getUserStatistics_noAuthentication_returnsUnauthorized() throws Exception {
        // Arrange: no setup needed, deliberately not logged in

        // Act
        ResultActions result = mockMvc.perform(get("/users/stats"));

        // Assert
        result
                .andExpect(status().isUnauthorized());
    }
}
