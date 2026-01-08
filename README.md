# Football World Cup Score Board

A simple Java library for managing live football match scores during the World Cup.

## Description

This library provides functionality to:
- Start a game with home and away teams (initial score 0-0)
- Finish a game (remove from scoreboard)
- Update game scores
- Get a summary of games ordered by total score (descending), with games having the same total score ordered by most recently added

## Build Instructions

### Prerequisites
- Java 11 or higher
- Maven 3.6 or higher

### Build and Test
```bash
mvn clean compile
mvn test
```

### Run Tests
```bash
mvn test
```

## Usage

```java
ScoreBoard scoreBoard = new ScoreBoard();

// Start a game
scoreBoard.startGame("Mexico", "Canada");

// Update score
scoreBoard.updateScore("Mexico", "Canada", 0, 5);

// Get summary
List<Match> summary = scoreBoard.getSummary();

// Finish a game
scoreBoard.finishGame("Mexico", "Canada");
```

## Assumptions and Design Decisions

_To be completed after implementation_

## Design Notes

_To be completed after implementation_

