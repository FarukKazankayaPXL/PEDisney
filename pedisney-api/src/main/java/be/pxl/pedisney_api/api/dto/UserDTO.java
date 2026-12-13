package be.pxl.pedisney_api.api.dto;

import be.pxl.pedisney_api.domain.User;

/**
 * What the API returns about a user. The password is deliberately left out.
 *
 * @param username the username
 * @param email the email address (used to log in)
 * @param userId the id of the user
 */
public record UserDTO(String username, String email, Long userId) {

    /**
     * Converts a {@link User} entity to this DTO, so the password is never exposed.
     *
     * @param user the entity the data is copied from
     */
    public UserDTO(User user) {
        this(user.getUsername(), user.getEmail(), user.getId());
    }
}
