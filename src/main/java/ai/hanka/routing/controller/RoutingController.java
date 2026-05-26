package ai.hanka.routing.controller;

import ai.hanka.routing.service.RouteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/routing")
public class RoutingController {

    private final RouteService routeService;

    public RoutingController(RouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping("/{origin}/{destination}")
    public RouteResponse route(
            @PathVariable String origin,
            @PathVariable String destination) {
        List<String> route = routeService.findRoute(origin, destination);
        return new RouteResponse(route);
    }

    public record RouteResponse(List<String> route) {
    }
}
