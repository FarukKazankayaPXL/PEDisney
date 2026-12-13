package be.pxl.pedisney_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import be.pxl.pedisney_api.domain.User;
import be.pxl.pedisney_api.exception.ResourceNotFoundException;

/**
 * Data layer for {@link User}. Spring creates the implementation itself based on {@link JpaRepository}
 * and the method names below.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Derived query: finds a user by email address.
     *
     * @param email the email address
     * @return the user, or an empty {@link Optional} if there is none
     */
    Optional<User> findByEmail(String email);

    /**
     * Derived query: checks whether an email address is already in use, without fetching the whole user.
     *
     * @param email the email address
     * @return {@code true} if a user with this address already exists
     */
    boolean existsByEmail(String email);

    /**
     * Finds a user by email address and throws a 404 exception if they do not exist.
     *
     * @param email the email address
     * @return the user found
     * @throws ResourceNotFoundException if there is no user with this address
     */
    default User findByEmailOrThrow(String email) {
        return findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }
}
