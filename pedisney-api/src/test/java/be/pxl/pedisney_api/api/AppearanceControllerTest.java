package be.pxl.pedisney_api.api;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.pxl.pedisney_api.api.dto.AppearanceDTO;
import be.pxl.pedisney_api.api.dto.AppearanceRequest;
import be.pxl.pedisney_api.api.dto.AppearanceSummaryDTO;
import be.pxl.pedisney_api.api.dto.FigureAppearancesDTO;
import be.pxl.pedisney_api.config.WebSecurityConfiguration;
import be.pxl.pedisney_api.exception.BadRequestException;
import be.pxl.pedisney_api.exception.ForbiddenActionException;
import be.pxl.pedisney_api.exception.ResourceNotFoundException;
import be.pxl.pedisney_api.service.AppearanceService;

/**
 * Tests only the {@link AppearanceController}: URLs, status codes, JSON and validation. The service is mocked.
 */
@WebMvcTest(AppearanceController.class)
@Import(WebSecurityConfiguration.class)
public class AppearanceControllerTest extends ControllerTestSupport {

    private static final String URL = "/disney/appearance";
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2026, 10, 1, 10, 33);

    @MockitoBean
    private AppearanceService appearanceService;

    // ---------- POST /disney/appearance ----------

    @Test
    public void registerAppearance_validRequest_returnsCreatedWithDisneyData() throws Exception {
        // Arrange
        String requestBody = """
            {"figure": "Mickey Mouse", "latitude": "50.95", "longitude": "5.35",
             "dateTime": "2026-10-01T10:33:00", "notes": "Waving!"}
            """;
        AppearanceRequest request = new AppearanceRequest(
                "Mickey Mouse", "50.95", "5.35", "2026-10-01T10:33:00", "Waving!");
        AppearanceDTO response = new AppearanceDTO("Mickey Mouse", 10L, 4703L,
                List.of("Fantasmic!", "World of Color"), "50.95", "5.35", DATE_TIME, "Waving!");
        when(appearanceService.registerAppearance(EMAIL, request)).thenReturn(response);

        // Act
        ResultActions result = mockMvc.perform(post(URL)
                .header(HttpHeaders.AUTHORIZATION, basicAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Assert
        result
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.figure").value("Mickey Mouse"))
                .andExpect(jsonPath("$.appearanceId").value(10))
                .andExpect(jsonPath("$.disneyId").value(4703))
                .andExpect(jsonPath("$.parkAttractions[0]").value("Fantasmic!"))
                .andExpect(jsonPath("$.notes").value("Waving!"));
    }

    @Test
    public void registerAppearance_notLoggedIn_returnsUnauthorized() throws Exception {
        // Arrange & Act
        ResultActions result = mockMvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"figure\": \"Mickey Mouse\", \"latitude\": \"50.95\", \"longitude\": \"5.35\"}"));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    @Test
    public void registerAppearance_missingFigure_returnsBadRequest() throws Exception {
        // Arrange & Act
        ResultActions result = mockMvc.perform(post(URL)
                .header(HttpHeaders.AUTHORIZATION, basicAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"latitude\": \"50.95\", \"longitude\": \"5.35\"}"));

        // Assert
        result
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0]").value("figure must not be blank"));
    }

    @Test
    public void registerAppearance_latitudeNotANumber_returnsBadRequest() throws Exception {
        // Arrange & Act
        ResultActions result = mockMvc.perform(post(URL)
                .header(HttpHeaders.AUTHORIZATION, basicAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"figure\": \"Mickey Mouse\", \"latitude\": \"abc\", \"longitude\": \"5.35\"}"));

        // Assert
        result
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0]").value("latitude must be a decimal number"));
    }

    @Test
    public void registerAppearance_unknownFigure_returnsBadRequest() throws Exception {
        // Arrange
        AppearanceRequest request = new AppearanceRequest("Mickey", "50.95", "5.35", null, null);
        when(appearanceService.registerAppearance(EMAIL, request))
                .thenThrow(new BadRequestException("Figure not found"));

        // Act
        ResultActions result = mockMvc.perform(post(URL)
                .header(HttpHeaders.AUTHORIZATION, basicAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"figure\": \"Mickey\", \"latitude\": \"50.95\", \"longitude\": \"5.35\"}"));

        // Assert
        result.andExpect(status().isBadRequest());
    }

    // ---------- GET /disney/appearance ----------

    @Test
    public void getAllAppearances_loggedIn_returnsAppearancesPerFigure() throws Exception {
        // Arrange
        AppearanceSummaryDTO summary = new AppearanceSummaryDTO(1L, "50.95", "5.35", DATE_TIME, "hi");
        when(appearanceService.findAllAppearances())
                .thenReturn(List.of(new FigureAppearancesDTO("Mickey Mouse", 4703L, List.of(summary))));

        // Act
        ResultActions result = mockMvc.perform(get(URL)
                .header(HttpHeaders.AUTHORIZATION, basicAuth()));

        // Assert
        result
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].figure").value("Mickey Mouse"))
                .andExpect(jsonPath("$[0].disneyId").value(4703))
                .andExpect(jsonPath("$[0].appearances[0].appearanceId").value(1));
    }

    @Test
    public void getAllAppearances_notLoggedIn_returnsUnauthorized() throws Exception {
        // Arrange & Act
        ResultActions result = mockMvc.perform(get(URL));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    // ---------- DELETE /disney/appearance/{id} ----------

    @Test
    public void deleteAppearance_ownAppearance_returnsOk() throws Exception {
        // Arrange & Act
        ResultActions result = mockMvc.perform(delete(URL + "/1")
                .header(HttpHeaders.AUTHORIZATION, basicAuth()));

        // Assert
        result.andExpect(status().isOk());
        verify(appearanceService).deleteAppearance(1L, EMAIL);
    }

    @Test
    public void deleteAppearance_notLoggedIn_returnsUnauthorized() throws Exception {
        // Arrange & Act
        ResultActions result = mockMvc.perform(delete(URL + "/1"));

        // Assert
        result.andExpect(status().isUnauthorized());
    }

    @Test
    public void deleteAppearance_appearanceOfAnotherUser_returnsForbidden() throws Exception {
        // Arrange
        doThrow(new ForbiddenActionException("Not your appearance"))
                .when(appearanceService).deleteAppearance(1L, EMAIL);

        // Act
        ResultActions result = mockMvc.perform(delete(URL + "/1")
                .header(HttpHeaders.AUTHORIZATION, basicAuth()));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    public void deleteAppearance_unknownId_returnsNotFound() throws Exception {
        // Arrange
        doThrow(new ResourceNotFoundException("Appearance", "id", 99L))
                .when(appearanceService).deleteAppearance(99L, EMAIL);

        // Act
        ResultActions result = mockMvc.perform(delete(URL + "/99")
                .header(HttpHeaders.AUTHORIZATION, basicAuth()));

        // Assert
        result.andExpect(status().isNotFound());
    }
}
