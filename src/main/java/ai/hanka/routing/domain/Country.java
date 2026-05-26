package ai.hanka.routing.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Minimal projection of the mledoze/countries dataset.
 * Only the fields required to build the land-border graph are bound.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Country(String cca3, List<String> borders) {
}
