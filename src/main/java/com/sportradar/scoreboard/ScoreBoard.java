package com.sportradar.scoreboard;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * A simple in-memory scoreboard for managing live football matches.
 * Supports starting games, finishing games, updating scores, and retrieving
 * a summary of matches ordered by total score (descending) and creation time (descending).
 */
public class ScoreBoard {
    private final Map<String, Match> activeMatches;

    public ScoreBoard() {
        this.activeMatches = new HashMap<>();
    }

    /**
     * Starts a new game with the given home and away teams.
     * Initial score is set to 0-0.
     *
     * @param homeTeam the name of the home team (must not be null or empty)
     * @param awayTeam the name of the away team (must not be null or empty)
     * @throws IllegalArgumentException if team names are null or empty
     * @throws IllegalStateException if a game with the same teams already exists
     */
    public void startGame(String homeTeam, String awayTeam) {
        validateTeamName(homeTeam, "Home team");
        validateTeamName(awayTeam, "Away team");

        String matchKey = createMatchKey(homeTeam, awayTeam);
        if (activeMatches.containsKey(matchKey)) {
            throw new IllegalStateException("Game already exists: " + homeTeam + " vs " + awayTeam);
        }

        Match match = new Match(homeTeam, awayTeam);
        activeMatches.put(matchKey, match);
    }

    /**
     * Finishes a game and removes it from the scoreboard.
     *
     * @param homeTeam the name of the home team (must not be null or empty)
     * @param awayTeam the name of the away team (must not be null or empty)
     * @throws IllegalArgumentException if team names are null or empty
     * @throws IllegalStateException if the game does not exist
     */
    public void finishGame(String homeTeam, String awayTeam) {
        validateTeamName(homeTeam, "Home team");
        validateTeamName(awayTeam, "Away team");

        String matchKey = createMatchKey(homeTeam, awayTeam);
        if (!activeMatches.containsKey(matchKey)) {
            throw new IllegalStateException("Game not found: " + homeTeam + " vs " + awayTeam);
        }

        activeMatches.remove(matchKey);
    }

    /**
     * Updates the score for an existing game.
     *
     * @param homeTeam the name of the home team (must not be null or empty)
     * @param awayTeam the name of the away team (must not be null or empty)
     * @param homeScore the new home team score (must not be negative)
     * @param awayScore the new away team score (must not be negative)
     * @throws IllegalArgumentException if team names are null/empty or scores are negative
     * @throws IllegalStateException if the game does not exist
     */
    public void updateScore(String homeTeam, String awayTeam, int homeScore, int awayScore) {
        validateTeamName(homeTeam, "Home team");
        validateTeamName(awayTeam, "Away team");
        validateScore(homeScore, "Home score");
        validateScore(awayScore, "Away score");

        String matchKey = createMatchKey(homeTeam, awayTeam);
        Match match = activeMatches.get(matchKey);
        if (match == null) {
            throw new IllegalStateException("Game not found: " + homeTeam + " vs " + awayTeam);
        }

        match.setHomeScore(homeScore);
        match.setAwayScore(awayScore);
    }

    /**
     * Returns a summary of all active games ordered by:
     * 1. Total score (descending)
     * 2. Creation time (descending - most recently added first)
     *
     * @return a list of matches sorted by total score and creation time
     */
    public List<Match> getSummary() {
        return activeMatches.values().stream()
                .sorted(Comparator.comparing(Match::getTotalScore).reversed()
                        .thenComparing(Comparator.comparing(Match::getCreatedAt).reversed()))
                .collect(Collectors.toList());
    }

    private void validateTeamName(String teamName, String fieldName) {
        if (teamName == null || teamName.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " name cannot be null or empty");
        }
    }

    private void validateScore(int score, String fieldName) {
        if (score < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
    }

    private String createMatchKey(String homeTeam, String awayTeam) {
        return homeTeam + "|" + awayTeam;
    }
}

