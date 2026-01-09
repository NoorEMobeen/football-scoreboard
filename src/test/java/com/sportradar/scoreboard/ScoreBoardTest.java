package com.sportradar.scoreboard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScoreBoardTest {

    private ScoreBoard scoreBoard;

    @BeforeEach
    void setUp() {
        scoreBoard = new ScoreBoard();
    }

    @Test
    void shouldStartGameWithHomeAndAwayTeams() {
        // Given
        String homeTeam = "Mexico";
        String awayTeam = "Canada";

        // When
        scoreBoard.startGame(homeTeam, awayTeam);

        // Then
        assertThat(scoreBoard.getSummary()).hasSize(1);
        Match match = scoreBoard.getSummary().get(0);
        assertThat(match.getHomeTeam()).isEqualTo(homeTeam);
        assertThat(match.getAwayTeam()).isEqualTo(awayTeam);
        assertThat(match.getHomeScore()).isZero();
        assertThat(match.getAwayScore()).isZero();
    }

    @Test
    void shouldThrowExceptionWhenStartingGameWithNullHomeTeam() {
        // Then
        assertThatThrownBy(() -> scoreBoard.startGame(null, "Canada"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Home team name cannot be null or empty");
    }

    @Test
    void shouldThrowExceptionWhenStartingGameWithNullAwayTeam() {
        // Then
        assertThatThrownBy(() -> scoreBoard.startGame("Mexico", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Away team name cannot be null or empty");
    }

    @Test
    void shouldThrowExceptionWhenStartingGameWithEmptyHomeTeam() {
        // Then
        assertThatThrownBy(() -> scoreBoard.startGame("", "Canada"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Home team name cannot be null or empty");
    }

    @Test
    void shouldThrowExceptionWhenStartingSameGameTwice() {
        // Given
        scoreBoard.startGame("Mexico", "Canada");

        // Then
        assertThatThrownBy(() -> scoreBoard.startGame("Mexico", "Canada"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Game already exists");
    }

    @Test
    void shouldFinishGameAndRemoveFromScoreboard() {
        // Given
        scoreBoard.startGame("Mexico", "Canada");
        assertThat(scoreBoard.getSummary()).hasSize(1);

        // When
        scoreBoard.finishGame("Mexico", "Canada");

        // Then
        assertThat(scoreBoard.getSummary()).isEmpty();
    }

    @Test
    void shouldThrowExceptionWhenFinishingNonExistentGame() {
        // Then
        assertThatThrownBy(() -> scoreBoard.finishGame("Mexico", "Canada"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Game not found");
    }

    @Test
    void shouldThrowExceptionWhenFinishingGameWithNullTeams() {
        // Then
        assertThatThrownBy(() -> scoreBoard.finishGame(null, "Canada"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldUpdateScoreForExistingGame() {
        // Given
        scoreBoard.startGame("Mexico", "Canada");

        // When
        scoreBoard.updateScore("Mexico", "Canada", 0, 5);

        // Then
        Match match = scoreBoard.getSummary().get(0);
        assertThat(match.getHomeScore()).isEqualTo(0);
        assertThat(match.getAwayScore()).isEqualTo(5);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentGame() {
        // Then
        assertThatThrownBy(() -> scoreBoard.updateScore("Mexico", "Canada", 1, 2))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Game not found");
    }

    @Test
    void shouldThrowExceptionWhenUpdatingScoreWithNegativeValues() {
        // Given
        scoreBoard.startGame("Mexico", "Canada");

        // Then
        assertThatThrownBy(() -> scoreBoard.updateScore("Mexico", "Canada", -1, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Home score cannot be negative");
    }

    @Test
    void shouldReturnEmptySummaryWhenNoGames() {
        // Then
        assertThat(scoreBoard.getSummary()).isEmpty();
    }

    @Test
    void shouldReturnSummaryOrderedByTotalScoreDescending() throws InterruptedException {
        // Given - Create matches in specific order
        scoreBoard.startGame("Mexico", "Canada");
        Thread.sleep(10); // Small delay to ensure different timestamps
        scoreBoard.startGame("Spain", "Brazil");
        Thread.sleep(10);
        scoreBoard.startGame("Germany", "France");

        // When - Update scores
        scoreBoard.updateScore("Mexico", "Canada", 0, 5);      // Total: 5
        scoreBoard.updateScore("Spain", "Brazil", 10, 2);      // Total: 12
        scoreBoard.updateScore("Germany", "France", 2, 2);     // Total: 4

        // Then - Should be ordered by total score descending
        List<Match> summary = scoreBoard.getSummary();
        assertThat(summary).hasSize(3);
        assertThat(summary.get(0).getTotalScore()).isEqualTo(12); // Spain - Brazil
        assertThat(summary.get(1).getTotalScore()).isEqualTo(5);  // Mexico - Canada
        assertThat(summary.get(2).getTotalScore()).isEqualTo(4);  // Germany - France
    }

    @Test
    void shouldOrderGamesWithSameTotalScoreByMostRecentFirst() throws InterruptedException {
        // Given - Create matches with same total score
        scoreBoard.startGame("Uruguay", "Italy");
        Thread.sleep(10);
        scoreBoard.startGame("Spain", "Brazil");
        Thread.sleep(10);
        scoreBoard.startGame("Germany", "France");

        // When - Update to same total scores
        scoreBoard.updateScore("Uruguay", "Italy", 6, 6);      // Total: 12, oldest
        scoreBoard.updateScore("Spain", "Brazil", 10, 2);      // Total: 12, most recent
        scoreBoard.updateScore("Germany", "France", 2, 2);     // Total: 4

        // Then - Games with same total (12) should be ordered by most recent first
        List<Match> summary = scoreBoard.getSummary();
        assertThat(summary).hasSize(3);
        assertThat(summary.get(0).getHomeTeam()).isEqualTo("Spain");   // Most recent with total 12
        assertThat(summary.get(1).getHomeTeam()).isEqualTo("Uruguay"); // Second most recent with total 12
        assertThat(summary.get(2).getHomeTeam()).isEqualTo("Germany"); // Total 4
    }
}

