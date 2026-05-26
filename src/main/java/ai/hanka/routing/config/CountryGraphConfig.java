package ai.hanka.routing.config;

import ai.hanka.routing.client.CountriesDataLoader;
import ai.hanka.routing.domain.CountryGraph;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Builds the {@link CountryGraph} singleton at start-up so request handling
 * never blocks on I/O or graph construction.
 */
@Configuration
public class CountryGraphConfig {

    private static final Logger LOG = LoggerFactory.getLogger(CountryGraphConfig.class);

    @Bean
    public CountryGraph countryGraph(CountriesDataLoader loader) {
        CountryGraph graph = CountryGraph.from(loader.load());
        LOG.info("Loaded country graph with {} countries", graph.size());
        return graph;
    }
}
