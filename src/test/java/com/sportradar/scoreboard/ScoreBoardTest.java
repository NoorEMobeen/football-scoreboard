package com.sportradar.scoreboard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
                .hasMessageContaining("Team name cannot be null or empty");
    }

    @Test
    void shouldThrowExceptionWhenStartingGameWithNullAwayTeam() {
        // Then
        assertThatThrownBy(() -> scoreBoard.startGame("Mexico", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Team name cannot be null or empty");
    }

    @Test
    void shouldThrowExceptionWhenStartingGameWithEmptyHomeTeam() {
        // Then
        assertThatThrownBy(() -> scoreBoard.startGame("", "Canada"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Team name cannot be null or empty");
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
                .hasMessageContaining("Score cannot be negative");
    }
}

