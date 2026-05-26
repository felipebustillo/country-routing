package ai.hanka.routing.service;

import ai.hanka.routing.domain.Country;
import ai.hanka.routing.domain.CountryGraph;
import ai.hanka.routing.exception.NoRouteFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RouteServiceTest {

    private RouteService service;

    @BeforeEach
    void setUp() {
        // Mini graph:
        //   AAA - BBB - CCC - DDD
        //          |
        //          XXX
        // ISL (island, no borders)
        // KKK (lone connected component, KKK - LLL)
        CountryGraph graph = CountryGraph.from(List.of(
                new Country("AAA", List.of("BBB")),
                new Country("BBB", List.of("AAA", "CCC", "XXX")),
                new Country("CCC", List.of("BBB", "DDD")),
                new Country("DDD", List.of("CCC")),
                new Country("XXX", List.of("BBB")),
                new Country("ISL", List.of()),
                new Country("KKK", List.of("LLL")),
                new Country("LLL", List.of("KKK"))
        ));
        service = new RouteService(graph);
    }

    @Test
    void returns_shortest_path_between_connected_countries() {
        assertThat(service.findRoute("AAA", "DDD"))
                .containsExactly("AAA", "BBB", "CCC", "DDD");
    }

    @Test
    void returns_single_node_when_origin_equals_destination() {
        assertThat(service.findRoute("AAA", "AAA"))
                .containsExactly("AAA");
    }

    @Test
    void normalises_case_and_whitespace() {
        assertThat(service.findRoute(" aaa ", "ddd"))
                .containsExactly("AAA", "BBB", "CCC", "DDD");
    }

    @Test
    void rejects_unknown_origin() {
        assertThatThrownBy(() -> service.findRoute("ZZZ", "AAA"))
                .isInstanceOf(NoRouteFoundException.class)
                .hasMessageContaining("origin");
    }

    @Test
    void rejects_unknown_destination() {
        assertThatThrownBy(() -> service.findRoute("AAA", "ZZZ"))
                .isInstanceOf(NoRouteFoundException.class)
                .hasMessageContaining("destination");
    }

    @Test
    void rejects_island_without_land_borders() {
        assertThatThrownBy(() -> service.findRoute("AAA", "ISL"))
                .isInstanceOf(NoRouteFoundException.class)
                .hasMessageContaining("No land route");
    }

    @Test
    void rejects_disconnected_components() {
        assertThatThrownBy(() -> service.findRoute("AAA", "KKK"))
                .isInstanceOf(NoRouteFoundException.class);
    }
}
