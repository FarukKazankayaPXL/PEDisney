package be.pxl.pedisney_api.repository.disney;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One figure as the Disney API returns it. Fields we do not need (films, images,
 * ...) are ignored. In the JSON the id is called {@code _id}; {@code @JsonProperty} maps it to {@code id}.
 *
 * @param id the id of the figure at Disney
 * @param name the name of the figure
 * @param parkAttractions the attractions of the figure, may be {@code null}
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DisneyCharacter(
        @JsonProperty("_id") Long id,
        String name,
        List<String> parkAttractions) {
}
