package be.pxl.pedisney_api.service;

import be.pxl.pedisney_api.api.dto.UserDTO;
import be.pxl.pedisney_api.api.dto.UserRequest;
import be.pxl.pedisney_api.api.dto.UserUpdateRequest;

/**
 * Service layer for users.
 */
public interface UserService {

    /**
     * Registers a new user. The password is stored encrypted.
     *
     * @param userRequest username, email and password of the new user
     * @return the new user as a DTO (without password)
     * @throws be.pxl.pedisney_api.exception.BadRequestException if the email address is already in use
     */
    UserDTO registerUser(UserRequest userRequest);

    /**
     * Changes the email address and/or password of the logged-in user.
     *
     * @param userId the id from the URL
     * @param loggedInEmail the email address of the logged-in user
     * @param userUpdateRequest the new values
     * @return the updated user as a DTO
     * @throws be.pxl.pedisney_api.exception.ForbiddenActionException if you change someone else's account
     * @throws be.pxl.pedisney_api.exception.BadRequestException if no field was given or the new email is already in use
     */
    UserDTO updateUser(Long userId, String loggedInEmail, UserUpdateRequest userUpdateRequest);
}
