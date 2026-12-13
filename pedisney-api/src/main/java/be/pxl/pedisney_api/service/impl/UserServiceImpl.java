package be.pxl.pedisney_api.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import be.pxl.pedisney_api.api.dto.UserDTO;
import be.pxl.pedisney_api.api.dto.UserRequest;
import be.pxl.pedisney_api.api.dto.UserUpdateRequest;
import be.pxl.pedisney_api.domain.User;
import be.pxl.pedisney_api.exception.BadRequestException;
import be.pxl.pedisney_api.exception.ForbiddenActionException;
import be.pxl.pedisney_api.repository.UserRepository;
import be.pxl.pedisney_api.service.UserService;

/**
 * Implementation of the {@link UserService}
 *
 * <p>Passwords are never stored in plain text; they go through the {@link PasswordEncoder} (BCrypt) first.
 * The service never returns the entity, only a {@link UserDTO} without password.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor injection
     *
     * @param userRepository storage of users
     * @param passwordEncoder encrypts passwords
     */
    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates a new user: first checks that the email address is free, then encrypts the password
     * and saves.
     *
     * @param userRequest username, email and password
     * @return the new user as a DTO
     * @throws BadRequestException if the email address is already in use
     */
    @Override
    public UserDTO registerUser(UserRequest userRequest) {
        if (userRepository.existsByEmail(userRequest.email())) {
            throw new BadRequestException("Email already in use: " + userRequest.email());
        }
        User user = new User(
                userRequest.username(),
                userRequest.email(),
                passwordEncoder.encode(userRequest.password()));
        return new UserDTO(userRepository.save(user));
    }

    /**
     * Updates the account of the logged-in user.
     *
     * <p>{@code @Transactional} makes all changes happen together in one database transaction: if
     * something fails, nothing is saved. Order: check the owner (403), check that there is at least
     * one field (400), then change email and password if they were given.
     *
     * @param userId the id from the URL
     * @param loggedInEmail the email address of the logged-in user
     * @param userUpdateRequest the new values
     * @return the updated user as a DTO
     * @throws ForbiddenActionException if the id is not that of the logged-in user
     * @throws BadRequestException if no field was given or the email is already in use
     */
    @Transactional
    @Override
    public UserDTO updateUser(Long userId, String loggedInEmail, UserUpdateRequest userUpdateRequest) {
        User loggedInUser = userRepository.findByEmailOrThrow(loggedInEmail);
        if (!loggedInUser.getId().equals(userId)) {
            throw new ForbiddenActionException("You can only update your own account");
        }
        if (userUpdateRequest.email() == null && userUpdateRequest.password() == null) {
            throw new BadRequestException("Provide at least an email or a password");
        }
        if (userUpdateRequest.email() != null) {
            updateEmail(loggedInUser, userUpdateRequest.email());
        }
        if (userUpdateRequest.password() != null) {
            loggedInUser.setPassword(passwordEncoder.encode(userUpdateRequest.password()));
        }
        return new UserDTO(userRepository.save(loggedInUser));
    }

    /**
     * Changes the email address.
     *
     * @param user the user being changed
     * @param newEmail the new email address
     * @throws BadRequestException if another user already has this email address
     */
    private void updateEmail(User user, String newEmail) {
        if (!newEmail.equals(user.getEmail())) {
            if (userRepository.existsByEmail(newEmail)) {
                throw new BadRequestException("Email already in use: " + newEmail);
            }
            user.setEmail(newEmail);
        }
    }
}
