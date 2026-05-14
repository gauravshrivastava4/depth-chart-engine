package com.fanduel.challenge.position.api;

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
class PositionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SportService sportService;

    private static final String SPORT_CODE = "NFL";

    private String baseUrl(final String sportCode) {
        return "/api/v1/sports/" + sportCode + "/positions";
    }

    @BeforeAll
    void setUpSport() {
        try {
            sportService.createSport(SPORT_CODE, "National Football League");
        } catch (Exception ignored) {
        }
    }

    @Test
    @DisplayName("POST: should create position with 201 Created")
    void post_createPosition() throws Exception {
        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "QB", "name": "Quarterback", "category": "OFFENSE", "displayOrder": 1}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST: should return 409 for duplicate position")
    void post_return409ForDuplicatePosition() throws Exception {
        final String json = """
                {"code": "DUP_POS", "name": "Duplicate", "category": "OFFENSE", "displayOrder": 99}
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
                                {"code": "PG", "name": "Point Guard", "category": "GUARD", "displayOrder": 1}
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
                                {"name": "Quarterback", "category": "OFFENSE", "displayOrder": 1}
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
                                {"code": "XX", "category": "OFFENSE", "displayOrder": 1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(containsString("name")));
    }

    @Test
    @DisplayName("POST: should return 400 for missing category")
    void post_return400ForMissingCategory() throws Exception {
        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "XX", "name": "Something", "displayOrder": 1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(containsString("category")));
    }

    @Test
    @DisplayName("POST: should return 400 for missing displayOrder")
    void post_return400ForMissingDisplayOrder() throws Exception {
        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "XX", "name": "Something", "category": "OFFENSE"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value(containsString("displayOrder")));
    }

    @Test
    @DisplayName("POST: should return 400 for blank code")
    void post_return400ForBlankCode() throws Exception {
        mockMvc.perform(post(baseUrl(SPORT_CODE))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code": "  ", "name": "Something", "category": "OFFENSE", "displayOrder": 1}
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
                                {"code": "PG", "name": "Point Guard", "category": "GUARD", "displayOrder": 1}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value("/api/v1/sports/INVALID/positions"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
