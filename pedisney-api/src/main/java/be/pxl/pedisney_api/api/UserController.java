package be.pxl.pedisney_api.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import be.pxl.pedisney_api.api.dto.UserDTO;
import be.pxl.pedisney_api.api.dto.UserRequest;
import be.pxl.pedisney_api.api.dto.UserUpdateRequest;
import be.pxl.pedisney_api.service.UserService;
import jakarta.validation.Valid;

/**
 * REST controller of the API layer for users: creating and updating an account.
 * The controller converts JSON, validates the input and delegates to the {@link UserService}.
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    /**
     * Constructor injection
     *
     * @param userService the service with the business logic for users
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * {@code POST /users}: creates a new user. This endpoint is public (no login required)
     *
     * @param userRequest the JSON body with username, email and password (validated with {@code @Valid})
     * @return the new user without password, with status 201 Created
     */
    @PostMapping
    public ResponseEntity<UserDTO> registerUser(@RequestBody @Valid UserRequest userRequest) {
        return new ResponseEntity<>(userService.registerUser(userRequest), HttpStatus.CREATED);
    }

    /**
     * {@code PUT /users/{userId}}: changes the email address and/or password of the logged-in user.
     * You can only change your own account, otherwise a 403 follows.
     *
     * @param userId the id from the URL
     * @param userUpdateRequest the JSON body with a new email and/or a new password
     * @param authentication the logged-in user
     * @return the updated user (status 200)
     */
    @PutMapping("/{userId}")
    public UserDTO updateUser(@PathVariable Long userId,
                              @RequestBody @Valid UserUpdateRequest userUpdateRequest,
                              Authentication authentication) {
        return userService.updateUser(userId, authentication.getName(), userUpdateRequest);
    }
}
