package be.pxl.pedisney_api.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import be.pxl.pedisney_api.api.dto.AppearanceDTO;
import be.pxl.pedisney_api.api.dto.AppearanceRequest;
import be.pxl.pedisney_api.api.dto.FigureAppearancesDTO;
import be.pxl.pedisney_api.domain.Appearance;
import be.pxl.pedisney_api.domain.User;
import be.pxl.pedisney_api.exception.BadRequestException;
import be.pxl.pedisney_api.exception.ForbiddenActionException;
import be.pxl.pedisney_api.repository.AppearanceRepository;
import be.pxl.pedisney_api.repository.UserRepository;
import be.pxl.pedisney_api.repository.disney.DisneyApiClient;
import be.pxl.pedisney_api.repository.disney.DisneyCharacter;
import be.pxl.pedisney_api.service.AppearanceStatistics;
import be.pxl.pedisney_api.service.DurationFormatter;

public class AppearanceServiceImplTest {

    private static final String EMAIL = "disneyrules@hotmail.com";

    private AppearanceRepository appearanceRepository;
    private UserRepository userRepository;
    private DisneyApiClient disneyApiClient;
    private AppearanceServiceImpl appearanceService;
    private User user;

    @BeforeEach
    public void setUp() {
        appearanceRepository = mock(AppearanceRepository.class);
        userRepository = mock(UserRepository.class);
        disneyApiClient = mock(DisneyApiClient.class);
        appearanceService = new AppearanceServiceImpl(appearanceRepository, userRepository, disneyApiClient,
                new AppearanceStatistics(new DurationFormatter()));

        user = new User("disneyfan1", EMAIL, "encoded");
        when(userRepository.findByEmailOrThrow(EMAIL)).thenReturn(user);
        when(disneyApiClient.findCharacterByExactName("Mickey Mouse"))
                .thenReturn(Optional.of(
                        new DisneyCharacter(4703L, "Mickey Mouse", List.of("Fantasmic!", "World of Color"))));
        when(appearanceRepository.save(any(Appearance.class))).thenAnswer(invocation -> {
            Appearance appearance = invocation.getArgument(0);
            appearance.setId(10L);
            return appearance;
        });
    }

    private AppearanceRequest request(String figure, String latitude, String longitude, String dateTime, String notes) {
        return new AppearanceRequest(figure, latitude, longitude, dateTime, notes);
    }

    private Appearance savedAppearance(long id, User owner) {
        Appearance appearance = new Appearance("Mickey Mouse", 4703L, "50.9", "5.3",
                LocalDateTime.of(2026, 10, 1, 10, 33), "hi", owner);
        appearance.setId(id);
        return appearance;
    }

    // ---------- registerAppearance ----------

    @Test
    public void registerAppearance_knownFigure_returnsAppearanceWithDisneyData() {
        // Arrange
        AppearanceRequest request = request("Mickey Mouse", "50.95", "5.35", "2026-10-01T10:33:00", "Waving!");

        // Act
        AppearanceDTO result = appearanceService.registerAppearance(EMAIL, request);

        // Assert
        assertEquals("Mickey Mouse", result.figure());
        assertEquals(Long.valueOf(10L), result.appearanceId());
        assertEquals(Long.valueOf(4703L), result.disneyId());
        assertEquals(List.of("Fantasmic!", "World of Color"), result.parkAttractions());
        assertEquals("50.95", result.latitude());
        assertEquals("5.35", result.longitude());
        assertEquals(LocalDateTime.of(2026, 10, 1, 10, 33), result.dateTime());
        assertEquals("Waving!", result.notes());
    }

    @Test
    public void registerAppearance_noNotesAndNoDateTime_usesDefaults() {
        // Arrange
        AppearanceRequest request = request("Mickey Mouse", "50.95", "5.35", null, null);
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);

        // Act
        AppearanceDTO result = appearanceService.registerAppearance(EMAIL, request);

        // Assert
        assertEquals("", result.notes());
        assertNotNull(result.dateTime());
        assertTrue(result.dateTime().isAfter(before));
    }

    @Test
    public void registerAppearance_figureWithoutParkAttractions_returnsEmptyList() {
        // Arrange
        when(disneyApiClient.findCharacterByExactName("Donald Duck"))
                .thenReturn(Optional.of(new DisneyCharacter(6L, "Donald Duck", null)));
        AppearanceRequest request = request("Donald Duck", "50.95", "5.35", null, null);

        // Act
        AppearanceDTO result = appearanceService.registerAppearance(EMAIL, request);

        // Assert
        assertTrue(result.parkAttractions().isEmpty());
    }

    @Test
    public void registerAppearance_unknownFigure_throwsBadRequestException() {
        // Arrange
        when(disneyApiClient.findCharacterByExactName("Mickey")).thenReturn(Optional.empty());
        AppearanceRequest request = request("Mickey", "50.95", "5.35", null, null);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> appearanceService.registerAppearance(EMAIL, request));
    }

    @Test
    public void registerAppearance_invalidDateTime_throwsBadRequestException() {
        // Arrange
        AppearanceRequest request = request("Mickey Mouse", "50.95", "5.35", "yesterday", null);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> appearanceService.registerAppearance(EMAIL, request));
    }

    @Test
    public void registerAppearance_latitudeAboveMaximum_throwsBadRequestException() {
        // Arrange
        AppearanceRequest request = request("Mickey Mouse", "90.5", "5.35", null, null);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> appearanceService.registerAppearance(EMAIL, request));
    }

    @Test
    public void registerAppearance_latitudeBelowMinimum_throwsBadRequestException() {
        // Arrange
        AppearanceRequest request = request("Mickey Mouse", "-91", "5.35", null, null);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> appearanceService.registerAppearance(EMAIL, request));
    }

    @Test
    public void registerAppearance_longitudeOutOfRange_throwsBadRequestException() {
        // Arrange
        AppearanceRequest request = request("Mickey Mouse", "50.95", "180.1", null, null);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> appearanceService.registerAppearance(EMAIL, request));
    }

    @Test
    public void registerAppearance_nonNumericCoordinate_throwsBadRequestException() {
        // Arrange
        AppearanceRequest request = request("Mickey Mouse", "abc", "5.35", null, null);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> appearanceService.registerAppearance(EMAIL, request));
    }

    @Test
    public void registerAppearance_coordinatesOnTheLimit_isAccepted() {
        // Arrange
        AppearanceRequest request = request("Mickey Mouse", "-90", "180", null, null);

        // Act
        AppearanceDTO result = appearanceService.registerAppearance(EMAIL, request);

        // Assert
        assertEquals("-90", result.latitude());
        assertEquals("180", result.longitude());
    }

    // ---------- findAllAppearances ----------

    @Test
    public void findAllAppearances_appearancesOfTwoFigures_groupsPerFigure() {
        // Arrange
        Appearance donald = new Appearance("Donald Duck", 6L, "1", "2",
                LocalDateTime.of(2026, 10, 2, 10, 0), "", user);
        donald.setId(3L);
        when(appearanceRepository.findAll())
                .thenReturn(List.of(savedAppearance(1, user), donald, savedAppearance(2, user)));

        // Act
        List<FigureAppearancesDTO> result = appearanceService.findAllAppearances();

        // Assert
        assertEquals(2, result.size());
        assertEquals(2, result.get(0).appearances().size());
        assertEquals(1, result.get(1).appearances().size());
    }

    // ---------- deleteAppearance ----------

    @Test
    public void deleteAppearance_ownAppearance_deletesIt() {
        // Arrange
        Appearance appearance = savedAppearance(1, user);
        when(appearanceRepository.findOrThrow(1L)).thenReturn(appearance);

        // Act
        appearanceService.deleteAppearance(1L, EMAIL);

        // Assert
        verify(appearanceRepository).delete(appearance);
    }

    @Test
    public void deleteAppearance_appearanceOfAnotherUser_throwsForbiddenActionException() {
        // Arrange
        User otherUser = new User("other", "other@mail.com", "encoded");
        when(appearanceRepository.findOrThrow(1L)).thenReturn(savedAppearance(1, otherUser));

        // Act & Assert
        assertThrows(ForbiddenActionException.class, () -> appearanceService.deleteAppearance(1L, EMAIL));
    }
}
