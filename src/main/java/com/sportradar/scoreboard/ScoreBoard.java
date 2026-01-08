package com.sportradar.scoreboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ScoreBoard {
    private final Map<String, Match> activeMatches;

    public ScoreBoard() {
        this.activeMatches = new HashMap<>();
    }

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

    public void finishGame(String homeTeam, String awayTeam) {
        validateTeamName(homeTeam, "Home team");
        validateTeamName(awayTeam, "Away team");

        String matchKey = createMatchKey(homeTeam, awayTeam);
        if (!activeMatches.containsKey(matchKey)) {
            throw new IllegalStateException("Game not found: " + homeTeam + " vs " + awayTeam);
        }

        activeMatches.remove(matchKey);
    }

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

