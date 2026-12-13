package be.pxl.pedisney_api.api;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import be.pxl.pedisney_api.domain.Appearance;
import be.pxl.pedisney_api.domain.User;
import be.pxl.pedisney_api.repository.disney.DisneyApiClient;
import be.pxl.pedisney_api.repository.disney.DisneyCharacter;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AppearanceApiTest extends ApiTestSupport {

    private static final String EMAIL = "disneyrules@hotmail.com";
    private static final String URL = "/disney/appearance";

    private static final String VALID_REQUEST = """
            {
              "figure": "Mickey Mouse",
              "latitude": "50.952883352744976",
              "longitude": "5.35049098423296",
              "dateTime": "2026-10-01T10:33:00",
              "notes": "Mickey was waving at me! For real!"
            }
            """;

    @MockitoBean
    private DisneyApiClient disneyApiClient;

    private User user;

    @BeforeEach
    public void setUp() {
        user = createUser("disneyfan1", EMAIL);
        when(disneyApiClient.findCharacterByExactName("Mickey Mouse"))
                .thenReturn(Optional.of(
                        new DisneyCharacter(4703L, "Mickey Mouse", List.of("Fantasmic!", "World of Color"))));
        when(disneyApiClient.findCharacterByExactName("Donald Duck"))
                .thenReturn(Optional.of(new DisneyCharacter(6L, "Donald Duck", List.of("Donald's Boat"))));
    }

    private Appearance saveAppearance(String figure, long disneyId, LocalDateTime dateTime, User owner) {
        return appearanceRepository.save(new Appearance(figure, disneyId, "50.9", "5.3", dateTime, "note", owner));
    }

    // ---------- POST /disney/appearance ----------

    @Test
    public void registerAppearance_validRequest_returnsCreatedWithDisneyData() throws Exception {
        // Arrange
        String authorization = basicAuth(EMAIL);

        // Act
        ResultActions result = mockMvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST));

        // Assert
        result
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.figure").value("Mickey Mouse"))
                .andExpect(jsonPath("$.appearanceId").isNumber())
                .andExpect(jsonPath("$.disneyId").value(4703))
                .andExpect(jsonPath("$.parkAttractions[0]").value("Fantasmic!"))
                .andExpect(jsonPath("$.parkAttractions[1]").value("World of Color"))
                .andExpect(jsonPath("$.latitude").value("50.952883352744976"))
                .andExpect(jsonPath("$.longitude").value("5.35049098423296"))
                .andExpect(jsonPath("$.dateTime").value("2026-10-01T10:33:00"))
                .andExpect(jsonPath("$.notes").value("Mickey was waving at me! For real!"));
        List<Appearance> saved = appearanceRepository.findByUserEmail(EMAIL);
        assertEquals(1, saved.size());
        assertEquals(Long.valueOf(4703L), saved.get(0).getDisneyId());
    }

    @Test
    public void registerAppearance_onlyRequiredFields_usesDefaults() throws Exception {
        // Arrange
        String authorization = basicAuth(EMAIL);
        String requestBody = "{\"figure\": \"Mickey Mouse\", \"latitude\": \"50.95\", \"longitude\": \"5.35\"}";

        // Act
        ResultActions result = mockMvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.notes").value(""))
                .andExpect(jsonPath("$.dateTime").isNotEmpty());
    }

    @Test
    public void registerAppearance_unknownFigure_returnsBadRequest() throws Exception {
        // Arrange
        when(disneyApiClient.findCharacterByExactName("Mickey")).thenReturn(Optional.empty());
        String authorization = basicAuth(EMAIL);
        String requestBody = "{\"figure\": \"Mickey\", \"latitude\": \"50.95\", \"longitude\": \"5.35\"}";

        // Act
        ResultActions result = mockMvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest());
    }

    @Test
    public void registerAppearance_missingRequiredFields_returnsBadRequest() throws Exception {
        // Arrange
        String authorization = basicAuth(EMAIL);
        String requestBody = "{\"figure\": \"Mickey Mouse\"}";

        // Act
        ResultActions result = mockMvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    public void registerAppearance_invalidDateTime_returnsBadRequest() throws Exception {
        // Arrange
        String authorization = basicAuth(EMAIL);
        String requestBody = "{\"figure\": \"Mickey Mouse\", \"latitude\": \"50.95\", \"longitude\": \"5.35\","
            + " \"dateTime\": \"yesterday\"}";

        // Act
        ResultActions result = mockMvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest());
    }

    @Test
    public void registerAppearance_nonNumericLatitude_returnsBadRequest() throws Exception {
        // Arrange
        String authorization = basicAuth(EMAIL);
        String requestBody = "{\"figure\": \"Mickey Mouse\", \"latitude\": \"abc\", \"longitude\": \"5.35\"}";

        // Act
        ResultActions result = mockMvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest());
    }

    @Test
    public void registerAppearance_latitudeOutOfRange_returnsBadRequest() throws Exception {
        // Arrange
        String authorization = basicAuth(EMAIL);
        String requestBody = "{\"figure\": \"Mickey Mouse\", \"latitude\": \"95\", \"longitude\": \"5.35\"}";

        // Act
        ResultActions result = mockMvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

        // Assert
        result
                .andExpect(status().isBadRequest());
    }

    @Test
    public void registerAppearance_noAuthentication_returnsUnauthorized() throws Exception {
        // Arrange: no setup needed, deliberately not logged in

        // Act
        ResultActions result = mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST));

        // Assert
        result
                .andExpect(status().isUnauthorized());
    }

    // ---------- GET /disney/appearance ----------

    @Test
    public void findAllAppearances_appearancesOfTwoFigures_returnsGroupedPerFigure() throws Exception {
        // Arrange
        User other = createUser("other", "other@mail.com");
        saveAppearance("Mickey Mouse", 4703, LocalDateTime.of(2026, 10, 1, 10, 33), user);
        saveAppearance("Donald Duck", 6, LocalDateTime.of(2026, 10, 2, 13, 50), user);
        saveAppearance("Mickey Mouse", 4703, LocalDateTime.of(2026, 10, 3, 17, 7), other);
        String authorization = basicAuth(EMAIL);

        // Act
        ResultActions result = mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, authorization));

        // Assert
        result
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].figure").value("Mickey Mouse"))
                .andExpect(jsonPath("$[0].disneyId").value(4703))
                .andExpect(jsonPath("$[0].appearances.length()").value(2))
                .andExpect(jsonPath("$[0].appearances[0].appearanceId").isNumber())
                .andExpect(jsonPath("$[0].appearances[0].latitude").value("50.9"))
                .andExpect(jsonPath("$[0].appearances[0].dateTime").value("2026-10-01T10:33:00"))
                .andExpect(jsonPath("$[1].figure").value("Donald Duck"))
                .andExpect(jsonPath("$[1].appearances.length()").value(1));
    }

    @Test
    public void findAllAppearances_noAppearances_returnsEmptyArray() throws Exception {
        // Arrange
        String authorization = basicAuth(EMAIL);

        // Act
        ResultActions result = mockMvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, authorization));

        // Assert
        result
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    public void findAllAppearances_noAuthentication_returnsUnauthorized() throws Exception {
        // Arrange: no setup needed, deliberately not logged in

        // Act
        ResultActions result = mockMvc.perform(get(URL));

        // Assert
        result
                .andExpect(status().isUnauthorized());
    }

    // ---------- DELETE /disney/appearance/{id} ----------

    @Test
    public void deleteAppearance_ownAppearance_returnsOkAndDeletesIt() throws Exception {
        // Arrange
        Appearance appearance = saveAppearance("Mickey Mouse", 4703, LocalDateTime.of(2026, 10, 1, 10, 33), user);
        String authorization = basicAuth(EMAIL);

        // Act
        ResultActions result = mockMvc.perform(delete(URL + "/" + appearance.getId()).header(HttpHeaders.AUTHORIZATION, authorization));

        // Assert
        result
                .andExpect(status().isOk());
        assertEquals(0, appearanceRepository.count());
    }

    @Test
    public void deleteAppearance_appearanceOfAnotherUser_returnsForbidden() throws Exception {
        // Arrange
        User other = createUser("other", "other@mail.com");
        Appearance appearance = saveAppearance("Mickey Mouse", 4703, LocalDateTime.of(2026, 10, 1, 10, 33), other);
        String authorization = basicAuth(EMAIL);

        // Act
        ResultActions result = mockMvc.perform(delete(URL + "/" + appearance.getId()).header(HttpHeaders.AUTHORIZATION, authorization));

        // Assert
        result
                .andExpect(status().isForbidden());
        assertEquals(1, appearanceRepository.count());
    }

    @Test
    public void deleteAppearance_unknownId_returnsNotFound() throws Exception {
        // Arrange
        String authorization = basicAuth(EMAIL);

        // Act
        ResultActions result = mockMvc.perform(delete(URL + "/9999").header(HttpHeaders.AUTHORIZATION, authorization));

        // Assert
        result
                .andExpect(status().isNotFound());
    }

    @Test
    public void deleteAppearance_noAuthentication_returnsUnauthorized() throws Exception {
        // Arrange
        Appearance appearance = saveAppearance("Mickey Mouse", 4703, LocalDateTime.of(2026, 10, 1, 10, 33), user);

        // Act
        ResultActions result = mockMvc.perform(delete(URL + "/" + appearance.getId()));

        // Assert
        result
                .andExpect(status().isUnauthorized());
        assertEquals(1, appearanceRepository.count());
    }

    // ---------- GET /users/stats ----------

    @Test
    public void getUserStatistics_appearancesOfSeveralUsers_onlyCountsOwnAppearances() throws Exception {
        // Arrange
        User other = createUser("other", "other@mail.com");
        saveAppearance("Mickey Mouse", 4703, LocalDateTime.of(2026, 10, 1, 10, 33), user);
        saveAppearance("Donald Duck", 6, LocalDateTime.of(2026, 10, 2, 13, 50), user);
        saveAppearance("Mickey Mouse", 4703, LocalDateTime.of(2026, 10, 3, 17, 7), user);
        // appearances of another user do not count
        saveAppearance("Donald Duck", 6, LocalDateTime.of(2026, 11, 1, 9, 0), other);
        String authorization = basicAuth(EMAIL);

        // Act
        ResultActions result = mockMvc.perform(get("/users/stats").header(HttpHeaders.AUTHORIZATION, authorization));

        // Assert
        result
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDisneyFiguresSpotted").value(3))
                .andExpect(jsonPath("$.uniqueSpottings").value(2))
                .andExpect(jsonPath("$.averageTimeBetweenSpottings").value("1 day 3 hours 17 minutes"))
                .andExpect(jsonPath("$.mostFoundFgures.disneyId").value(4703))
                .andExpect(jsonPath("$.mostFoundFgures.name").value("Mickey Mouse"))
                .andExpect(jsonPath("$.mostFoundFgures.amountOfTimesSpotted").value(2))
                .andExpect(jsonPath("$.mostFoundFgures.lastTimeSpotted").value("2026-10-03T17:07:00"));
    }
}
