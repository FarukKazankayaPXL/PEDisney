package be.pxl.pedisney_api.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class AppearanceTest {

    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2026, 10, 1, 10, 33);

    private User user;
    private Appearance appearance;

    @BeforeEach
    public void setUp() {
        user = new User("disneyfan1", "disneyrules@hotmail.com", "secret");
        appearance = new Appearance("Mickey Mouse", 4703L, "50.95", "5.35", DATE_TIME, "Waving!", user);
    }

    @Test
    public void constructor_withValues_setsAllFields() {
        // Arrange & Act (see setUp)

        // Assert
        assertNull(appearance.getId());
        assertEquals("Mickey Mouse", appearance.getFigure());
        assertEquals(Long.valueOf(4703L), appearance.getDisneyId());
        assertEquals("50.95", appearance.getLatitude());
        assertEquals("5.35", appearance.getLongitude());
        assertEquals(DATE_TIME, appearance.getDateTime());
        assertEquals("Waving!", appearance.getNotes());
        assertSame(user, appearance.getUser());
    }

    @Test
    public void constructor_withoutArguments_createsEmptyAppearance() {
        // Arrange & Act
        Appearance empty = new Appearance();

        // Assert
        assertNull(empty.getId());
        assertNull(empty.getFigure());
        assertNull(empty.getDisneyId());
        assertNull(empty.getLatitude());
        assertNull(empty.getLongitude());
        assertNull(empty.getDateTime());
        assertNull(empty.getNotes());
        assertNull(empty.getUser());
    }

    @Test
    public void setId_newValue_changesId() {
        // Arrange & Act
        appearance.setId(10L);

        // Assert
        assertEquals(Long.valueOf(10L), appearance.getId());
    }

    @Test
    public void setFigure_newValue_changesFigure() {
        // Arrange & Act
        appearance.setFigure("Donald Duck");

        // Assert
        assertEquals("Donald Duck", appearance.getFigure());
    }

    @Test
    public void setDisneyId_newValue_changesDisneyId() {
        // Arrange & Act
        appearance.setDisneyId(6L);

        // Assert
        assertEquals(Long.valueOf(6L), appearance.getDisneyId());
    }

    @Test
    public void setLatitude_newValue_changesLatitude() {
        // Arrange & Act
        appearance.setLatitude("-12.5");

        // Assert
        assertEquals("-12.5", appearance.getLatitude());
    }

    @Test
    public void setLongitude_newValue_changesLongitude() {
        // Arrange & Act
        appearance.setLongitude("120.1");

        // Assert
        assertEquals("120.1", appearance.getLongitude());
    }

    @Test
    public void setDateTime_newValue_changesDateTime() {
        // Arrange
        LocalDateTime other = LocalDateTime.of(2027, 1, 2, 3, 4);

        // Act
        appearance.setDateTime(other);

        // Assert
        assertEquals(other, appearance.getDateTime());
    }

    @Test
    public void setNotes_newValue_changesNotes() {
        // Arrange & Act
        appearance.setNotes("New note");

        // Assert
        assertEquals("New note", appearance.getNotes());
    }

    @Test
    public void setUser_newValue_changesUser() {
        // Arrange
        User other = new User("other", "other@mail.com", "secret");

        // Act
        appearance.setUser(other);

        // Assert
        assertSame(other, appearance.getUser());
    }
}
