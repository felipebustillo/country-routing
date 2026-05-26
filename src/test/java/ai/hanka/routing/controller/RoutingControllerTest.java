package ai.hanka.routing.controller;

import ai.hanka.routing.exception.GlobalExceptionHandler;
import ai.hanka.routing.exception.NoRouteFoundException;
import ai.hanka.routing.service.RouteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RoutingController.class)
@Import(GlobalExceptionHandler.class)
class RoutingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RouteService routeService;

    @Test
    void returns_route_for_connected_countries() throws Exception {
        given(routeService.findRoute(eq("CZE"), eq("ITA")))
                .willReturn(List.of("CZE", "AUT", "ITA"));

        mockMvc.perform(get("/routing/{o}/{d}", "CZE", "ITA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"))
                .andExpect(jsonPath("$.route[2]").value("ITA"));
    }

    @Test
    void returns_400_when_no_land_route_exists() throws Exception {
        willThrow(new NoRouteFoundException("No land route between ISL and ESP"))
                .given(routeService).findRoute(eq("ISL"), eq("ESP"));

        mockMvc.perform(get("/routing/{o}/{d}", "ISL", "ESP"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("No land route between ISL and ESP"));
    }

    @Test
    void returns_400_for_unknown_country_code() throws Exception {
        willThrow(new NoRouteFoundException("Unknown origin country: ZZZ"))
                .given(routeService).findRoute(eq("ZZZ"), eq("ESP"));

        mockMvc.perform(get("/routing/{o}/{d}", "ZZZ", "ESP"))
                .andExpect(status().isBadRequest());
    }
}
