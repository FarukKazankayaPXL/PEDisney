package be.pxl.pedisney_api.service.impl;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import be.pxl.pedisney_api.domain.User;
import be.pxl.pedisney_api.repository.UserRepository;

/**
 * Loads the user from the database for Spring Security (Baeldung, option 6.1).
 * The "username" you log in with via Basic Auth is the email address.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Constructor injection
     *
     * @param userRepository to look up the user
     */
    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Called by Spring Security on every request with Basic Auth. Finds the user by email and
     * passes on their encrypted password. Spring Security compares it with the entered
     * password itself via the {@code PasswordEncoder}.
     *
     * @param email the "username" from the Basic Auth header, which is the email address
     * @return the user's details with the role USER
     * @throws UsernameNotFoundException if no user with this email address exists (gives 401)
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("No user found with email " + email));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles("USER")
                .build();
    }
}
