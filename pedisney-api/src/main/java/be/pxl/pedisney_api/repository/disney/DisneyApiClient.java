package be.pxl.pedisney_api.repository.disney;

import be.pxl.pedisney_api.exception.DisneyApiException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Optional;

/**
 * Fetches data from the external Disney API (https://disneyapi.dev).
 */
@Component
public class DisneyApiClient {

    private static final String CHARACTER_URL = "https://api.disneyapi.dev/character";

    private final RestTemplate restTemplate;

    /**
     * Constructor injection
     *
     * @param restTemplate the HTTP client used to call the Disney API
     */
    public DisneyApiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Finds a Disney figure by name.
     *
     * <p>The Disney API searches on part of the name and therefore returns multiple figures. 
     * That is why we filter on an exact, case-sensitive match ourselves. 
     * The name is encoded as a URL variable, so spaces and characters such as {@code &} are passed correctly.
     *
     * @param name the exact name of the figure
     * @return the figure, or an empty {@link Optional} if there is no exact match
     * @throws DisneyApiException if the Disney API is unreachable
     */
    public Optional<DisneyCharacter> findCharacterByExactName(String name) {
        // Variables are strictly encoded, so e.g. spaces and '&' in the name are passed correctly.
        URI uri = UriComponentsBuilder.fromUriString(CHARACTER_URL)
                .queryParam("name", "{name}")
                .encode()
                .buildAndExpand(name)
                .toUri();
        DisneyCharacterResponse response;
        try {
            response = restTemplate.getForObject(uri, DisneyCharacterResponse.class);
        } catch (RestClientException e) {
            throw new DisneyApiException("Could not reach the Disney API", e);
        }
        if (response == null || response.data() == null) {
            return Optional.empty();
        }
        return response.data().stream()
                .filter(character -> name.equals(character.name()))
                .findFirst();
    }
}
