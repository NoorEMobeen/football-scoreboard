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

### Assumptions
1. **Team Names**: Team names are case-sensitive and must be non-null and non-empty strings. "Mexico" and "mexico" are considered different teams.
2. **Unique Games**: A game cannot be started twice with the same home and away team combination. Attempting to start the same game again will throw an `IllegalStateException`.
3. **Score Validation**: Scores must be non-negative integers. Negative scores are not allowed and will throw an `IllegalArgumentException`.
4. **In-Memory Storage**: All data is stored in memory using Java collections. No persistence layer is implemented.
5. **Match Identity**: Two matches are considered the same if they have the same home team and away team, regardless of scores.
6. **Ordering**: When multiple games have the same total score, they are ordered by creation time (most recently added first).

### Design Decisions

1. **TDD Approach**: The solution was developed using Test-Driven Development (TDD), following the Red-Green-Refactor cycle. Each feature was implemented by first writing failing tests, then implementing the minimal code to pass, and finally refactoring.

2. **SOLID Principles**:
   - **Single Responsibility**: `Match` class is responsible only for representing a match, while `ScoreBoard` manages match operations.
   - **Open/Closed**: The design allows extension without modification (e.g., adding new match types).
   - **Liskov Substitution**: Not directly applicable in this simple design, but prepared for future extensions.
   - **Interface Segregation**: Kept simple with focused public methods.
   - **Dependency Inversion**: Uses in-memory collections, but could easily be extended to use abstractions.

3. **Data Structure Choice**: 
   - Used `HashMap<String, Match>` for O(1) lookup when starting, finishing, or updating games.
   - Match key is created as `"homeTeam|awayTeam"` to ensure uniqueness.

4. **Sorting Strategy**: 
   - Summary uses Java Streams API with `Comparator.comparing()` for clean, readable sorting logic.
   - Primary sort: Total score (descending)
   - Secondary sort: Creation time (descending - most recent first)

5. **Error Handling**:
   - Validation errors throw `IllegalArgumentException` (invalid input)
   - State errors throw `IllegalStateException` (invalid operation on current state)
   - Clear, descriptive error messages for debugging

6. **Immutability**: 
   - Team names and creation time are immutable (final fields)
   - Scores are mutable to allow updates
   - Summary returns a new list to prevent external modification

7. **Testing Strategy**:
   - Unit tests for each method with edge cases
   - Integration test matching the exact example from requirements
   - Used AssertJ for fluent, readable assertions
   - Used JUnit 5 for modern testing features

## Project Structure

```
football-scoreboard/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    ├── main/java/com/sportradar/scoreboard/
    │   ├── Match.java          # Domain model representing a match
    │   └── ScoreBoard.java     # Main service class managing matches
    └── test/java/com/sportradar/scoreboard/
        ├── MatchTest.java                    # Unit tests for Match
        ├── ScoreBoardTest.java               # Unit tests for ScoreBoard
        └── ScoreBoardIntegrationTest.java    # Integration tests
```

## Commit History

The project follows a clear TDD commit history:
- Each feature implemented with separate commits for Red (tests) and Green (implementation) phases
- Edge cases and validation added incrementally
- Integration tests added to verify complete workflows
- Documentation and code quality improvements in separate commits

This demonstrates a clean, professional development approach suitable for production code.

