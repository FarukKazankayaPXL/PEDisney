package be.pxl.pedisney_api.api;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import be.pxl.pedisney_api.api.dto.MostFoundFigureDTO;
import be.pxl.pedisney_api.api.dto.UserStatsDTO;
import be.pxl.pedisney_api.config.WebSecurityConfiguration;
import be.pxl.pedisney_api.service.StatisticsService;

/**
 * Tests only the {@link StatisticsController}: URL, status code and JSON. The service is mocked.
 */
@WebMvcTest(StatisticsController.class)
@Import(WebSecurityConfiguration.class)
public class StatisticsControllerTest extends ControllerTestSupport {

    @MockitoBean
    private StatisticsService statisticsService;

    @Test
    public void getStatistics_loggedIn_returnsStatisticsOfThatUser() throws Exception {
        // Arrange
        MostFoundFigureDTO mostFound = new MostFoundFigureDTO(
                4703L, "Mickey Mouse", 2, LocalDateTime.of(2026, 10, 3, 17, 7));
        when(statisticsService.getUserStatistics(EMAIL))
                .thenReturn(new UserStatsDTO(3, 2, "1 day 3 hours 17 minutes", mostFound));

        // Act
        ResultActions result = mockMvc.perform(get("/users/stats")
                .header(HttpHeaders.AUTHORIZATION, basicAuth()));

        // Assert
        result
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDisneyFiguresSpotted").value(3))
                .andExpect(jsonPath("$.uniqueSpottings").value(2))
                .andExpect(jsonPath("$.averageTimeBetweenSpottings").value("1 day 3 hours 17 minutes"))
                .andExpect(jsonPath("$.mostFoundFgures.name").value("Mickey Mouse"))
                .andExpect(jsonPath("$.mostFoundFgures.amountOfTimesSpotted").value(2));
    }

    @Test
    public void getStatistics_notLoggedIn_returnsUnauthorized() throws Exception {
        // Arrange & Act
        ResultActions result = mockMvc.perform(get("/users/stats"));

        // Assert
        result.andExpect(status().isUnauthorized());
    }
}
