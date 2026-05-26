package ai.hanka.routing.client;

import ai.hanka.routing.domain.Country;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * Loads the country dataset from a remote URL on demand.
 * The dataset is small enough (~250 entries) to keep entirely in memory,
 * so we fetch once at application start-up and never again.
 *
 * <p>Note: {@code raw.githubusercontent.com} serves the JSON file with a
 * {@code text/plain} content type, so we fetch the body as a string and
 * deserialise it explicitly instead of relying on content-negotiation.
 */
@Component
public class CountriesDataLoader {

    private static final TypeReference<List<Country>> COUNTRY_LIST_TYPE =
            new TypeReference<>() {
            };

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String datasetUrl;

    public CountriesDataLoader(
            ObjectMapper objectMapper,
            @Value("${countries.dataset-url}") String datasetUrl) {
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
        this.datasetUrl = datasetUrl;
    }

    public List<Country> load() {
        String body = restClient.get()
                .uri(datasetUrl)
                .retrieve()
                .body(String.class);
        if (body == null || body.isBlank()) {
            throw new IllegalStateException("Empty response from " + datasetUrl);
        }
        return objectMapper.readValue(body, COUNTRY_LIST_TYPE);
    }
}
