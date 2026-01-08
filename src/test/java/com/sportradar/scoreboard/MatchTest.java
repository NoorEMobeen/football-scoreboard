package com.sportradar.scoreboard;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MatchTest {

    @Test
    void shouldCreateMatchWithHomeAndAwayTeams() {
        // Given
        String homeTeam = "Mexico";
        String awayTeam = "Canada";

        // When
        Match match = new Match(homeTeam, awayTeam);

        // Then
        assertThat(match.getHomeTeam()).isEqualTo(homeTeam);
        assertThat(match.getAwayTeam()).isEqualTo(awayTeam);
    }

    @Test
    void shouldHaveInitialScoreOfZeroZero() {
        // Given
        Match match = new Match("Mexico", "Canada");

        // Then
        assertThat(match.getHomeScore()).isZero();
        assertThat(match.getAwayScore()).isZero();
    }
}

