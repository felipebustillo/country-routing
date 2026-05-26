package ai.hanka.routing.domain;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Immutable adjacency-list representation of the land-border graph
 * between countries identified by their cca3 code.
 */
public final class CountryGraph {

    private final Map<String, Set<String>> adjacency;

    private CountryGraph(Map<String, Set<String>> adjacency) {
        this.adjacency = adjacency;
    }

    public static CountryGraph from(List<Country> countries) {
        Map<String, Set<String>> adjacency = new HashMap<>(countries.size() * 2);
        for (Country country : countries) {
            if (country.cca3() == null) {
                continue;
            }
            List<String> borders = country.borders() == null ? List.of() : country.borders();
            adjacency.put(country.cca3(), new HashSet<>(borders));
        }
        return new CountryGraph(Collections.unmodifiableMap(adjacency));
    }

    public boolean contains(String cca3) {
        return adjacency.containsKey(cca3);
    }

    public Set<String> neighbours(String cca3) {
        return adjacency.getOrDefault(cca3, Set.of());
    }

    public int size() {
        return adjacency.size();
    }
}
