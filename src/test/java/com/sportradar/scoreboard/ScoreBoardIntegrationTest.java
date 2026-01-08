package com.sportradar.scoreboard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ScoreBoardIntegrationTest {

    private ScoreBoard scoreBoard;

    @BeforeEach
    void setUp() {
        scoreBoard = new ScoreBoard();
    }

    @Test
    void shouldReturnSummaryMatchingExampleFromRequirements() throws InterruptedException {
        // Given - Start games in the order they appear in the example
        scoreBoard.startGame("Mexico", "Canada");
        Thread.sleep(10);
        scoreBoard.startGame("Spain", "Brazil");
        Thread.sleep(10);
        scoreBoard.startGame("Germany", "France");
        Thread.sleep(10);
        scoreBoard.startGame("Uruguay", "Italy");
        Thread.sleep(10);
        scoreBoard.startGame("Argentina", "Australia");

        // When - Update scores to match example
        scoreBoard.updateScore("Mexico", "Canada", 0, 5);
        scoreBoard.updateScore("Spain", "Brazil", 10, 2);
        scoreBoard.updateScore("Germany", "France", 2, 2);
        scoreBoard.updateScore("Uruguay", "Italy", 6, 6);
        scoreBoard.updateScore("Argentina", "Australia", 3, 1);

        // Then - Summary should match the expected order from requirements:
        // 1. Uruguay 6 - Italy 6 (total: 12, most recent)
        // 2. Spain 10 - Brazil 2 (total: 12, second most recent)
        // 3. Mexico 0 - Canada 5 (total: 5)
        // 4. Argentina 3 - Australia 1 (total: 4)
        // 5. Germany 2 - France 2 (total: 4, least recent)
        List<Match> summary = scoreBoard.getSummary();

        assertThat(summary).hasSize(5);

        // Verify first match (highest total, most recent)
        Match first = summary.get(0);
        assertThat(first.getHomeTeam()).isEqualTo("Uruguay");
        assertThat(first.getAwayTeam()).isEqualTo("Italy");
        assertThat(first.getHomeScore()).isEqualTo(6);
        assertThat(first.getAwayScore()).isEqualTo(6);
        assertThat(first.getTotalScore()).isEqualTo(12);

        // Verify second match (same total, second most recent)
        Match second = summary.get(1);
        assertThat(second.getHomeTeam()).isEqualTo("Spain");
        assertThat(second.getAwayTeam()).isEqualTo("Brazil");
        assertThat(second.getHomeScore()).isEqualTo(10);
        assertThat(second.getAwayScore()).isEqualTo(2);
        assertThat(second.getTotalScore()).isEqualTo(12);

        // Verify third match
        Match third = summary.get(2);
        assertThat(third.getHomeTeam()).isEqualTo("Mexico");
        assertThat(third.getAwayTeam()).isEqualTo("Canada");
        assertThat(third.getHomeScore()).isEqualTo(0);
        assertThat(third.getAwayScore()).isEqualTo(5);
        assertThat(third.getTotalScore()).isEqualTo(5);

        // Verify fourth match (same total as fifth, but more recent)
        Match fourth = summary.get(3);
        assertThat(fourth.getHomeTeam()).isEqualTo("Argentina");
        assertThat(fourth.getAwayTeam()).isEqualTo("Australia");
        assertThat(fourth.getHomeScore()).isEqualTo(3);
        assertThat(fourth.getAwayScore()).isEqualTo(1);
        assertThat(fourth.getTotalScore()).isEqualTo(4);

        // Verify fifth match (same total as fourth, but less recent)
        Match fifth = summary.get(4);
        assertThat(fifth.getHomeTeam()).isEqualTo("Germany");
        assertThat(fifth.getAwayTeam()).isEqualTo("France");
        assertThat(fifth.getHomeScore()).isEqualTo(2);
        assertThat(fifth.getAwayScore()).isEqualTo(2);
        assertThat(fifth.getTotalScore()).isEqualTo(4);
    }

    @Test
    void shouldHandleCompleteWorkflow() {
        // Given
        scoreBoard.startGame("TeamA", "TeamB");
        scoreBoard.startGame("TeamC", "TeamD");

        // When - Update scores
        scoreBoard.updateScore("TeamA", "TeamB", 2, 1);
        scoreBoard.updateScore("TeamC", "TeamD", 3, 3);

        // Then
        List<Match> summary = scoreBoard.getSummary();
        assertThat(summary).hasSize(2);
        assertThat(summary.get(0).getTotalScore()).isEqualTo(6); // TeamC vs TeamD
        assertThat(summary.get(1).getTotalScore()).isEqualTo(3); // TeamA vs TeamB

        // When - Finish a game
        scoreBoard.finishGame("TeamA", "TeamB");

        // Then
        summary = scoreBoard.getSummary();
        assertThat(summary).hasSize(1);
        assertThat(summary.get(0).getHomeTeam()).isEqualTo("TeamC");
    }
}

