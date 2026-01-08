package com.sportradar.scoreboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    public List<Match> getSummary() {
        return new ArrayList<>(activeMatches.values());
    }

    private void validateTeamName(String teamName, String fieldName) {
        if (teamName == null || teamName.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " name cannot be null or empty");
        }
    }

    private String createMatchKey(String homeTeam, String awayTeam) {
        return homeTeam + "|" + awayTeam;
    }
}

