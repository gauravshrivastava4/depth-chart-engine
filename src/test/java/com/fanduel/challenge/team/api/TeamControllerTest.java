package com.fanduel.challenge.team.api;

import com.fanduel.challenge.sport.service.SportService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TeamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SportService sportService;

    private static final String SPORT_CODE = "NFL";

    private String baseUrl(final String sportCode) {
        return "/api/v1/sports/" + sportCode + "/teams";
    }

    @BeforeAll
    void setUpSport() {
        try {
            sportService.createSport(SPORT_CODE, "National Football League");
        } catch (Exception ignored) {
        }
    }

    @Test
    @DisplayName("POST: should create team with 201 Created")
    void post_createTeam() throws Exception {
        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "TB", "name": "Buccaneers"}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST: should return 409 for duplicate team")
    void post_return409ForDuplicateTeam() throws Exception {
        final String json = """
                {"code": "DUP_TEAM", "name": "Duplicate Team"}
                """;

        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("DUPLICATE_RESOURCE"));
    }

    @Test
    @DisplayName("POST: should return 404 for non-existent sport")
    void post_return404ForNonExistentSport() throws Exception {
        mockMvc.perform(post(baseUrl("INVALID"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "LAL", "name": "Lakers"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("SPORT_NOT_FOUND"));
    }

    @Test
    @DisplayName("POST: should return 400 for missing code")
    void post_return400ForMissingCode() throws Exception {
        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Some Team"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(containsString("code")));
    }

    @Test
    @DisplayName("POST: should return 400 for missing name")
    void post_return400ForMissingName() throws Exception {
        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "XYZ"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(containsString("name")));
    }

    @Test
    @DisplayName("POST: should return 400 for blank code")
    void post_return400ForBlankCode() throws Exception {
        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "  ", "name": "Some Team"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("POST: should return 400 for blank name")
    void post_return400ForBlankName() throws Exception {
        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "BLK", "name": "  "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("POST: should return 400 for empty body")
    void post_return400ForEmptyBody() throws Exception {
        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("POST: error response should include path")
    void post_errorResponseIncludesPath() throws Exception {
        mockMvc.perform(post(baseUrl("INVALID"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "XX", "name": "Team"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value("/api/v1/sports/INVALID/teams"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
