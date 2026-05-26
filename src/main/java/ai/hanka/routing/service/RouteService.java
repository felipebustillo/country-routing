package ai.hanka.routing.service;

import ai.hanka.routing.domain.CountryGraph;
import ai.hanka.routing.exception.NoRouteFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Computes the shortest land route (fewest border crossings) between two
 * countries using breadth-first search over the {@link CountryGraph}.
 * Complexity: O(V + E), with V ≈ 250 and E in the low thousands —
 * effectively constant time per request.
 */
@Service
public class RouteService {

    private final CountryGraph graph;

    public RouteService(CountryGraph graph) {
        this.graph = graph;
    }

    public List<String> findRoute(String origin, String destination) {
        String from = normalise(origin);
        String to = normalise(destination);

        if (!graph.contains(from)) {
            throw new NoRouteFoundException("Unknown origin country: " + origin);
        }
        if (!graph.contains(to)) {
            throw new NoRouteFoundException("Unknown destination country: " + destination);
        }
        if (from.equals(to)) {
            return List.of(from);
        }

        Map<String, String> parent = new HashMap<>();
        Deque<String> queue = new ArrayDeque<>();
        parent.put(from, null);
        queue.add(from);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            for (String neighbour : graph.neighbours(current)) {
                if (parent.containsKey(neighbour)) {
                    continue;
                }
                parent.put(neighbour, current);
                if (neighbour.equals(to)) {
                    return reconstruct(parent, to);
                }
                queue.add(neighbour);
            }
        }

        throw new NoRouteFoundException(
                "No land route between " + from + " and " + to);
    }

    private static String normalise(String cca3) {
        return Objects.requireNonNull(cca3, "country code must not be null")
                .trim()
                .toUpperCase(Locale.ROOT);
    }

    private static List<String> reconstruct(Map<String, String> parent, String destination) {
        List<String> path = new ArrayList<>();
        for (String node = destination; node != null; node = parent.get(node)) {
            path.add(node);
        }
        Collections.reverse(path);
        return List.copyOf(path);
    }
}
