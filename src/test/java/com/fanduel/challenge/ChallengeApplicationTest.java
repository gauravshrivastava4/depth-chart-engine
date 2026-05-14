package com.fanduel.challenge;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifies the Spring application context starts successfully.
 */
@SpringBootTest
@ActiveProfiles("test")
class ChallengeApplicationTest {

    @Test
    @DisplayName("context loads")
    void contextLoads() {
    }
}
