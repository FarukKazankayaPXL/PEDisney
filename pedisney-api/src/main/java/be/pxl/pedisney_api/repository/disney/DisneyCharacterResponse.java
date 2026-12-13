package be.pxl.pedisney_api.repository.disney;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * The full response of the Disney API: an object with a {@code data} field. That is usually a list,
 * but for an exact search by id sometimes a single object. {@code ACCEPT_SINGLE_VALUE_AS_ARRAY} makes sure
 * both forms are read as a list.
 *
 * @param data the figures found
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DisneyCharacterResponse(
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        List<DisneyCharacter> data) {
}
