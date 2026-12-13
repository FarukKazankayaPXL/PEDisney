package be.pxl.pedisney_api.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class UserTest {

    @Test
    public void constructor_withValues_setsAllFields() {
        // Arrange & Act
        User user = new User("disneyfan1", "disneyrules@hotmail.com", "secret");

        // Assert
        assertNull(user.getId());
        assertEquals("disneyfan1", user.getUsername());
        assertEquals("disneyrules@hotmail.com", user.getEmail());
        assertEquals("secret", user.getPassword());
    }

    @Test
    public void constructor_withoutArguments_createsEmptyUser() {
        // Arrange & Act
        User user = new User();

        // Assert
        assertNull(user.getId());
        assertNull(user.getUsername());
        assertNull(user.getEmail());
        assertNull(user.getPassword());
    }

    @Test
    public void setUsername_newValue_changesUsername() {
        // Arrange
        User user = new User("old", "a@mail.com", "secret");

        // Act
        user.setUsername("new");

        // Assert
        assertEquals("new", user.getUsername());
    }

    @Test
    public void setEmail_newValue_changesEmail() {
        // Arrange
        User user = new User("fan", "old@mail.com", "secret");

        // Act
        user.setEmail("new@mail.com");

        // Assert
        assertEquals("new@mail.com", user.getEmail());
    }

    @Test
    public void setPassword_newValue_changesPassword() {
        // Arrange
        User user = new User("fan", "a@mail.com", "old");

        // Act
        user.setPassword("new");

        // Assert
        assertEquals("new", user.getPassword());
    }

    @Test
    public void setId_newValue_changesId() {
        // Arrange
        User user = new User("fan", "a@mail.com", "secret");

        // Act
        user.setId(5L);

        // Assert
        assertEquals(Long.valueOf(5L), user.getId());
    }
}
