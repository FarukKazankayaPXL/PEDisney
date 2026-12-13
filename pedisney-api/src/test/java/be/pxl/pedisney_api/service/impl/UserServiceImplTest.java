package be.pxl.pedisney_api.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.security.crypto.password.PasswordEncoder;

import be.pxl.pedisney_api.api.dto.UserDTO;
import be.pxl.pedisney_api.api.dto.UserRequest;
import be.pxl.pedisney_api.api.dto.UserUpdateRequest;
import be.pxl.pedisney_api.domain.User;
import be.pxl.pedisney_api.exception.BadRequestException;
import be.pxl.pedisney_api.exception.ForbiddenActionException;
import be.pxl.pedisney_api.repository.UserRepository;

public class UserServiceImplTest {

    private static final String EMAIL = "disneyrules@hotmail.com";

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserServiceImpl userService;
    private User existingUser;

    @BeforeEach
    public void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        userService = new UserServiceImpl(userRepository, passwordEncoder);

        existingUser = new User("disneyfan1", EMAIL, "encoded-mylittlepony");
        existingUser.setId(1L);

        when(passwordEncoder.encode("secret")).thenReturn("encoded-secret");
        when(passwordEncoder.encode("newsecret")).thenReturn("encoded-newsecret");
        when(userRepository.save(any(User.class))).thenReturn(existingUser);
        when(userRepository.findByEmailOrThrow(EMAIL)).thenReturn(existingUser);
    }

    // ---------- registerUser ----------

    @Test
    public void registerUser_newUser_returnsTheNewUser() {
        // Arrange
        UserRequest request = new UserRequest("newfan", "new@mail.com", "secret");
        User savedUser = new User("newfan", "new@mail.com", "encoded-secret");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        UserDTO result = userService.registerUser(request);

        // Assert
        assertEquals("newfan", result.username());
        assertEquals("new@mail.com", result.email());
    }

    @Test
    public void registerUser_newUser_encodesThePassword() {
        // Arrange
        UserRequest request = new UserRequest("newfan", "new@mail.com", "secret");

        // Act
        userService.registerUser(request);

        // Assert
        verify(passwordEncoder).encode("secret");
    }

    @Test
    public void registerUser_emailAlreadyInUse_throwsBadRequestException() {
        // Arrange
        UserRequest request = new UserRequest("newfan", "new@mail.com", "secret");
        when(userRepository.existsByEmail("new@mail.com")).thenReturn(true);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> userService.registerUser(request));
    }

    // ---------- updateUser ----------

    @Test
    public void updateUser_emailAndPassword_changesBoth() {
        // Arrange
        UserUpdateRequest request = new UserUpdateRequest("changed@mail.com", "newsecret");

        // Act
        UserDTO result = userService.updateUser(1L, EMAIL, request);

        // Assert
        assertEquals("changed@mail.com", result.email());
        assertEquals("changed@mail.com", existingUser.getEmail());
        assertEquals("encoded-newsecret", existingUser.getPassword());
    }

    @Test
    public void updateUser_onlyPassword_keepsTheEmail() {
        // Arrange
        UserUpdateRequest request = new UserUpdateRequest(null, "newsecret");

        // Act
        userService.updateUser(1L, EMAIL, request);

        // Assert
        assertEquals(EMAIL, existingUser.getEmail());
        assertEquals("encoded-newsecret", existingUser.getPassword());
    }

    @Test
    public void updateUser_onlyEmail_keepsThePassword() {
        // Arrange
        UserUpdateRequest request = new UserUpdateRequest("changed@mail.com", null);

        // Act
        userService.updateUser(1L, EMAIL, request);

        // Assert
        assertEquals("changed@mail.com", existingUser.getEmail());
        assertEquals("encoded-mylittlepony", existingUser.getPassword());
    }

    @Test
    public void updateUser_sameEmailAsBefore_isAllowed() {
        // Arrange
        UserUpdateRequest request = new UserUpdateRequest(EMAIL, null);

        // Act
        userService.updateUser(1L, EMAIL, request);

        // Assert
        assertEquals(EMAIL, existingUser.getEmail());
    }

    @Test
    public void updateUser_emailInUseByAnotherUser_throwsBadRequestException() {
        // Arrange
        UserUpdateRequest request = new UserUpdateRequest("taken@mail.com", null);
        when(userRepository.existsByEmail("taken@mail.com")).thenReturn(true);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> userService.updateUser(1L, EMAIL, request));
        assertEquals(EMAIL, existingUser.getEmail());
    }

    @Test
    public void updateUser_noFieldsProvided_throwsBadRequestException() {
        // Arrange
        UserUpdateRequest request = new UserUpdateRequest(null, null);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> userService.updateUser(1L, EMAIL, request));
    }

    @Test
    public void updateUser_otherUsersAccount_throwsForbiddenActionException() {
        // Arrange
        UserUpdateRequest request = new UserUpdateRequest(null, "newsecret");

        // Act & Assert
        assertThrows(ForbiddenActionException.class, () -> userService.updateUser(2L, EMAIL, request));
        assertEquals("encoded-mylittlepony", existingUser.getPassword());
    }
}
