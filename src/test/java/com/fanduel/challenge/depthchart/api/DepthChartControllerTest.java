package com.fanduel.challenge.depthchart.api;

import com.fanduel.challenge.depthchart.api.dto.AddPlayerRequest;
import com.fanduel.challenge.depthchart.repository.DepthChartRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * API tests for the DepthChartController REST endpoints.
 * Intentionally uses the default profile so the data loader populates sport/team/position metadata.
 */
@SpringBootTest
@AutoConfigureMockMvc
class DepthChartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DepthChartRepository depthChartRepository;

    private static final String BASE_URL = "/api/v1/teams/TB/depth-chart";

    @BeforeEach
    void setUp() {
        depthChartRepository.clear();
    }

    private void addPlayer(final String positionCode, final int number, final String name, final Integer depth) throws Exception {
        final AddPlayerRequest request = new AddPlayerRequest(
                new AddPlayerRequest.PlayerInfo(number, name), depth);
        mockMvc.perform(post(BASE_URL + "/positions/" + positionCode + "/players")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

    @Test
    @DisplayName("POST: should add player to depth chart with 201 Created")
    void post_addPlayerToDepthChart() throws Exception {
        final String requestJson = """
                {
                    "player": {
                        "number": 12,
                        "name": "Tom Brady"
                    },
                    "depth": 0
                }
                """;

        mockMvc.perform(post(BASE_URL + "/positions/QB/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST: should add player with null depth to end of list")
    void post_addPlayerWithNullDepth() throws Exception {
        addPlayer("QB", 12, "Tom Brady", 0);

        final String requestJson = """
                {
                    "player": {
                        "number": 11,
                        "name": "Blaine Gabbert"
                    }
                }
                """;

        mockMvc.perform(post(BASE_URL + "/positions/QB/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated());

        mockMvc.perform(get(BASE_URL + "/positions/QB/players/12/backups"))
                .andExpect(jsonPath("$[0].number").value(11));
    }

    @Test
    @DisplayName("POST: should return 400 for missing player object")
    void post_return400ForMissingPlayer() throws Exception {
        mockMvc.perform(post(BASE_URL + "/positions/QB/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"depth\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(containsString("player")));
    }

    @Test
    @DisplayName("POST: should return 400 for missing player name")
    void post_return400ForMissingPlayerName() throws Exception {
        mockMvc.perform(post(BASE_URL + "/positions/QB/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"player\": {\"number\": 12}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(containsString("name")));
    }

    @Test
    @DisplayName("POST: should return 400 for missing player number")
    void post_return400ForMissingPlayerNumber() throws Exception {
        mockMvc.perform(post(BASE_URL + "/positions/QB/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"player\": {\"name\": \"Tom Brady\"}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(containsString("number")));
    }

    @Test
    @DisplayName("POST: should return 400 for negative player number")
    void post_return400ForNegativePlayerNumber() throws Exception {
        mockMvc.perform(post(BASE_URL + "/positions/QB/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"player\": {\"number\": -1, \"name\": \"Tom Brady\"}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("POST: should return 400 for depth exceeding list size")
    void post_return400ForDepthExceedingListSize() throws Exception {
        addPlayer("QB", 12, "Tom Brady", 0);

        final String requestJson = """
                {
                    "player": {
                        "number": 11,
                        "name": "Blaine Gabbert"
                    },
                    "depth": 5
                }
                """;

        mockMvc.perform(post(BASE_URL + "/positions/QB/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_DEPTH"));
    }

    @Test
    @DisplayName("POST: should return 400 for negative depth")
    void post_return400ForNegativeDepth() throws Exception {
        final String requestJson = """
                {
                    "player": {
                        "number": 12,
                        "name": "Tom Brady"
                    },
                    "depth": -1
                }
                """;

        mockMvc.perform(post(BASE_URL + "/positions/QB/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_DEPTH"));
    }

    @Test
    @DisplayName("POST: should return 404 for invalid team")
    void post_return404ForInvalidTeam() throws Exception {
        final String requestJson = """
                {
                    "player": {
                        "number": 12,
                        "name": "Tom Brady"
                    },
                    "depth": 0
                }
                """;

        mockMvc.perform(post("/api/v1/teams/INVALID/depth-chart/positions/QB/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TEAM_NOT_FOUND"));
    }

    @Test
    @DisplayName("POST: should return 404 for invalid position")
    void post_return404ForInvalidPosition() throws Exception {
        final String requestJson = """
                {
                    "player": {
                        "number": 12,
                        "name": "Tom Brady"
                    },
                    "depth": 0
                }
                """;

        mockMvc.perform(post(BASE_URL + "/positions/INVALID/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("POSITION_NOT_FOUND"));
    }

    @Test
    @DisplayName("DELETE: should remove player from depth chart")
    void delete_removePlayerFromDepthChart() throws Exception {
        addPlayer("QB", 12, "Tom Brady", 0);

        mockMvc.perform(delete(BASE_URL + "/positions/QB/players/12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(12))
                .andExpect(jsonPath("$.name").value("Tom Brady"));
    }

    @Test
    @DisplayName("DELETE: should return 204 No Content for player not at position")
    void delete_return204ForPlayerNotAtPosition() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/positions/QB/players/99"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("DELETE: should return 404 for invalid team")
    void delete_return404ForInvalidTeam() throws Exception {
        mockMvc.perform(delete("/api/v1/teams/INVALID/depth-chart/positions/QB/players/12"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TEAM_NOT_FOUND"));
    }

    @Test
    @DisplayName("DELETE: should return 404 for invalid position")
    void delete_return404ForInvalidPosition() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/positions/INVALID/players/12"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("POSITION_NOT_FOUND"));
    }

    @Test
    @DisplayName("GET backups: should return backups for player")
    void getBackups_returnBackupsForPlayer() throws Exception {
        addPlayer("QB", 12, "Tom Brady", 0);
        addPlayer("QB", 11, "Blaine Gabbert", 1);
        addPlayer("QB", 2, "Kyle Trask", 2);

        mockMvc.perform(get(BASE_URL + "/positions/QB/players/12/backups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].number").value(11))
                .andExpect(jsonPath("$[1].number").value(2));
    }

    @Test
    @DisplayName("GET backups: should return empty list for player not at position")
    void getBackups_returnEmptyListForPlayerNotAtPosition() throws Exception {
        mockMvc.perform(get(BASE_URL + "/positions/QB/players/99/backups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET backups: should return 404 for invalid team")
    void getBackups_return404ForInvalidTeam() throws Exception {
        mockMvc.perform(get("/api/v1/teams/INVALID/depth-chart/positions/QB/players/12/backups"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TEAM_NOT_FOUND"));
    }

    @Test
    @DisplayName("GET backups: should return 404 for invalid position")
    void getBackups_return404ForInvalidPosition() throws Exception {
        mockMvc.perform(get(BASE_URL + "/positions/INVALID/players/12/backups"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("POSITION_NOT_FOUND"));
    }

    @Test
    @DisplayName("GET depth chart: should return full depth chart")
    void getDepthChart_returnFullDepthChart() throws Exception {
        addPlayer("QB", 12, "Tom Brady", 0);
        addPlayer("LWR", 13, "Mike Evans", 0);

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teamCode").value("TB"))
                .andExpect(jsonPath("$.teamName").value("Buccaneers"))
                .andExpect(jsonPath("$.positions").isMap())
                .andExpect(jsonPath("$.positions.QB").isArray());
    }

    @Test
    @DisplayName("GET depth chart: should return 404 for invalid team")
    void getDepthChart_return404ForInvalidTeam() throws Exception {
        mockMvc.perform(get("/api/v1/teams/INVALID/depth-chart"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TEAM_NOT_FOUND"));
    }

    @Test
    @DisplayName("GET depth chart: position keys should preserve display order (offense before defense before special teams)")
    void getDepthChart_positionKeysPreserveDisplayOrder() throws Exception {
        addPlayer("QB", 12, "Tom Brady", 0);
        addPlayer("LWR", 13, "Mike Evans", 0);

        MvcResult result = mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        JsonNode positions = root.get("positions");

        List<String> keys = new ArrayList<>();
        positions.fieldNames().forEachRemaining(keys::add);

        int qbIndex = keys.indexOf("QB");
        int lwrIndex = keys.indexOf("LWR");
        assertTrue(qbIndex >= 0 && lwrIndex >= 0, "Both QB and LWR should be present");
        assertTrue(qbIndex < lwrIndex,
                "QB (offense) should appear before LWR (offense, higher displayOrder) — got " + keys);
    }

    @Test
    @DisplayName("errorResponse: should include all error fields for not found")
    void errorResponse_includeAllFieldsForNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/teams/INVALID/depth-chart"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("TEAM_NOT_FOUND"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/api/v1/teams/INVALID/depth-chart"));
    }

    @Test
    @DisplayName("errorResponse: should include all error fields for validation error")
    void errorResponse_includeAllFieldsForValidationError() throws Exception {
        mockMvc.perform(post(BASE_URL + "/positions/QB/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"player\": {\"name\": \"Tom Brady\"}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").value("/api/v1/teams/TB/depth-chart/positions/QB/players"));
    }

    @Test
    @DisplayName("fullFlow: should handle complete PDF example flow")
    void fullFlow_handleCompletePdfExampleFlow() throws Exception {
        addPlayer("QB", 12, "Tom Brady", 0);
        addPlayer("QB", 11, "Blaine Gabbert", 1);
        addPlayer("QB", 2, "Kyle Trask", 2);
        addPlayer("LWR", 13, "Mike Evans", 0);
        addPlayer("LWR", 1, "Jaelon Darden", 1);
        addPlayer("LWR", 10, "Scott Miller", 2);

        // getBackups(QB, TomBrady) -> [BlaineGabbert, KyleTrask]
        mockMvc.perform(get(BASE_URL + "/positions/QB/players/12/backups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // getBackups(LWR, JaelonDarden) -> [ScottMiller]
        mockMvc.perform(get(BASE_URL + "/positions/LWR/players/1/backups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].number").value(10));

        // getBackups(QB, MikeEvans) -> []
        mockMvc.perform(get(BASE_URL + "/positions/QB/players/13/backups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // removePlayerFromDepthChart(LWR, MikeEvans) -> MikeEvans
        mockMvc.perform(delete(BASE_URL + "/positions/LWR/players/13"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(13));

        // getBackups(LWR, JaelonDarden) -> [ScottMiller]
        mockMvc.perform(get(BASE_URL + "/positions/LWR/players/1/backups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].number").value(10));
    }
}
