package be.pxl.pedisney_api.api;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.pxl.pedisney_api.api.dto.UserDTO;
import be.pxl.pedisney_api.api.dto.UserRequest;
import be.pxl.pedisney_api.api.dto.UserUpdateRequest;
import be.pxl.pedisney_api.config.WebSecurityConfiguration;
import be.pxl.pedisney_api.exception.BadRequestException;
import be.pxl.pedisney_api.exception.ForbiddenActionException;
import be.pxl.pedisney_api.service.UserService;

/**
 * Tests only the {@link UserController}: URLs, status codes, JSON and validation. The service is mocked.
 */
@WebMvcTest(UserController.class)
@Import(WebSecurityConfiguration.class)
public class UserControllerTest extends ControllerTestSupport {

    @MockitoBean
    private UserService userService;

    // ---------- POST /users ----------

    @Test
    public void registerUser_validRequest_returnsCreatedWithoutPassword() throws Exception {
        // Arrange
        String requestBody = """
            {"username": "disneyfan1", "email": "disneyrules@hotmail.com", "password": "mylittlepony"}
            """;
        when(userService.registerUser(new UserRequest("disneyfan1", EMAIL, PASSWORD)))
                .thenReturn(new UserDTO("disneyfan1", EMAIL, 1L));

        // Act
        ResultActions result = mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Assert
        result
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("disneyfan1"))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.password").doesNotExist());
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
                .andExpect(jsonPath("$[0]").value("email must be a valid email address"));
    }

    @Test
    public void registerUser_blankUsername_returnsBadRequest() throws Exception {
        // Arrange
        String requestBody = "{\"username\": \"\", \"email\": \"fan@mail.com\", \"password\": \"secret\"}";

        // Act
        ResultActions result = mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0]").value("username must not be blank"));
    }

    @Test
    public void registerUser_emailAlreadyInUse_returnsBadRequest() throws Exception {
        // Arrange
        String requestBody = "{\"username\": \"fan\", \"email\": \"fan@mail.com\", \"password\": \"secret\"}";
        when(userService.registerUser(new UserRequest("fan", "fan@mail.com", "secret")))
                .thenThrow(new BadRequestException("Email already in use"));

        // Act
        ResultActions result = mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    // ---------- PUT /users/{id} ----------

    @Test
    public void updateUser_loggedIn_returnsUpdatedUser() throws Exception {
        // Arrange
        when(userService.updateUser(1L, EMAIL, new UserUpdateRequest(null, "newsecret")))
                .thenReturn(new UserDTO("disneyfan1", EMAIL, 1L));

        // Act
        ResultActions result = mockMvc.perform(put("/users/1")
                .header(HttpHeaders.AUTHORIZATION, basicAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\": \"newsecret\"}"));

        // Assert
        result
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.email").value(EMAIL));
    }

    @Test
    public void updateUser_notLoggedIn_returnsUnauthorized() throws Exception {
        // Arrange & Act
        ResultActions result = mockMvc.perform(put("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\": \"newsecret\"}"));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    @Test
    public void updateUser_wrongPassword_returnsUnauthorized() throws Exception {
        // Arrange
        String wrongCredentials = "Basic ZGlzbmV5cnVsZXNAaG90bWFpbC5jb206d3Jvbmc=";

        // Act
        ResultActions result = mockMvc.perform(put("/users/1")
                .header(HttpHeaders.AUTHORIZATION, wrongCredentials)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\": \"newsecret\"}"));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    @Test
    public void updateUser_otherUsersAccount_returnsForbidden() throws Exception {
        // Arrange
        when(userService.updateUser(2L, EMAIL, new UserUpdateRequest(null, "newsecret")))
                .thenThrow(new ForbiddenActionException("You can only update your own account"));

        // Act
        ResultActions result = mockMvc.perform(put("/users/2")
                .header(HttpHeaders.AUTHORIZATION, basicAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\": \"newsecret\"}"));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    public void updateUser_invalidEmail_returnsBadRequest() throws Exception {
        // Arrange & Act
        ResultActions result = mockMvc.perform(put("/users/1")
                .header(HttpHeaders.AUTHORIZATION, basicAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": \"not-an-email\"}"));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    @Test
    public void updateUser_noFieldsProvided_returnsBadRequest() throws Exception {
        // Arrange
        when(userService.updateUser(1L, EMAIL, new UserUpdateRequest(null, null)))
                .thenThrow(new BadRequestException("Provide at least an email or a password"));

        // Act
        ResultActions result = mockMvc.perform(put("/users/1")
                .header(HttpHeaders.AUTHORIZATION, basicAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"));

        // Assert
        result.andExpect(status().isBadRequest());
    }
}
