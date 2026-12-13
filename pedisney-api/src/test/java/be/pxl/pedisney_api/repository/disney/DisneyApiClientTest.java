package be.pxl.pedisney_api.repository.disney;

import be.pxl.pedisney_api.exception.DisneyApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DisneyApiClientTest {

    private static final URI MICKEY_URI = URI.create("https://api.disneyapi.dev/character?name=Mickey%20Mouse");

    private RestTemplate restTemplate;
    private DisneyApiClient client;

    @BeforeEach
    public void setUp() {
        restTemplate = mock(RestTemplate.class);
        client = new DisneyApiClient(restTemplate);
    }

    private DisneyCharacterResponse responseWithMickeyAndLion() {
        DisneyCharacter lion = new DisneyCharacter(3942L, "Lion (Mickey Mouse Works)", List.of());
        DisneyCharacter mickey = new DisneyCharacter(4703L, "Mickey Mouse", List.of("Fantasmic!", "World of Color"));
        return new DisneyCharacterResponse(List.of(lion, mickey));
    }

    @Test
    public void findCharacterByExactName_exactNameInResults_returnsThatCharacter() {
        // Arrange
        when(restTemplate.getForObject(MICKEY_URI, DisneyCharacterResponse.class))
                .thenReturn(responseWithMickeyAndLion());

        // Act
        Optional<DisneyCharacter> result = client.findCharacterByExactName("Mickey Mouse");

        // Assert
        assertTrue(result.isPresent());
        assertEquals(Long.valueOf(4703L), result.get().id());
        assertEquals("Mickey Mouse", result.get().name());
        assertEquals(2, result.get().parkAttractions().size());
        assertEquals("Fantasmic!", result.get().parkAttractions().get(0));
    }

    @Test
    public void findCharacterByExactName_noExactMatch_returnsEmptyOptional() {
        // Arrange
        when(restTemplate.getForObject(URI.create("https://api.disneyapi.dev/character?name=Mickey"),
                DisneyCharacterResponse.class)).thenReturn(responseWithMickeyAndLion());

        // Act
        Optional<DisneyCharacter> result = client.findCharacterByExactName("Mickey");

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void findCharacterByExactName_differentCase_returnsEmptyOptional() {
        // Arrange
        when(restTemplate.getForObject(URI.create("https://api.disneyapi.dev/character?name=mickey%20mouse"),
                DisneyCharacterResponse.class)).thenReturn(responseWithMickeyAndLion());

        // Act
        Optional<DisneyCharacter> result = client.findCharacterByExactName("mickey mouse");

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void findCharacterByExactName_emptyData_returnsEmptyOptional() {
        // Arrange
        when(restTemplate.getForObject(MICKEY_URI, DisneyCharacterResponse.class))
                .thenReturn(new DisneyCharacterResponse(List.of()));

        // Act
        Optional<DisneyCharacter> result = client.findCharacterByExactName("Mickey Mouse");

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void findCharacterByExactName_missingData_returnsEmptyOptional() {
        // Arrange
        when(restTemplate.getForObject(MICKEY_URI, DisneyCharacterResponse.class))
                .thenReturn(new DisneyCharacterResponse(null));

        // Act
        Optional<DisneyCharacter> result = client.findCharacterByExactName("Mickey Mouse");

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void findCharacterByExactName_noResponse_returnsEmptyOptional() {
        // Arrange (an unstubbed mock returns null)

        // Act
        Optional<DisneyCharacter> result = client.findCharacterByExactName("Mickey Mouse");

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void findCharacterByExactName_specialCharactersInName_areEncodedInTheUrl() {
        // Arrange
        DisneyCharacter chipAndDale = new DisneyCharacter(1L, "Chip & Dale", List.of());
        when(restTemplate.getForObject(URI.create("https://api.disneyapi.dev/character?name=Chip%20%26%20Dale"),
                DisneyCharacterResponse.class)).thenReturn(new DisneyCharacterResponse(List.of(chipAndDale)));

        // Act
        Optional<DisneyCharacter> result = client.findCharacterByExactName("Chip & Dale");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Chip & Dale", result.get().name());
    }

    @Test
    public void findCharacterByExactName_apiNotReachable_throwsDisneyApiException() {
        // Arrange
        when(restTemplate.getForObject(MICKEY_URI, DisneyCharacterResponse.class))
                .thenThrow(new ResourceAccessException("down"));

        // Act & Assert
        assertThrows(DisneyApiException.class, () -> client.findCharacterByExactName("Mickey Mouse"));
    }
}
