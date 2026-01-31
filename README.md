# Memory Card Game

Java 17 Swing memory (flip) game with configurable grid sizes, themes, simple animations, and local high scores. The project uses a clean MVC separation, persists scores to the user’s home directory, and includes unit tests for the core model.

## Build and Run

```bash
mvn clean package
java -jar target/memory-card-game-1.0.jar
```

IDE: Import as Maven project (IntelliJ IDEA: Open; Eclipse: File → Import → Existing Maven Projects). Ensure JDK 17 is configured.

## Tests

```bash
mvn test
```

A recent `mvn test` run should pass once Maven is available in your environment.

## Manual QA Checklist

- Start game and confirm all cards are face-down.
- Flip two matching cards: remain face-up and disabled.
- Flip two non-matching cards: flip back after ~750 ms; other inputs disabled during delay.
- UI responsive during animations.
- Pause/Resume: timer stops/starts and cards locked while paused.
- High scores persist across sessions; file created under user home.
- Keyboard navigation: arrows move focus; Enter/Space flips focused card.
- Resize window: grid layout intact and icons scale.

## Controls

- Click or press Enter/Space on a focused card to flip.
- Arrow keys move focus across the grid.
- Mismatch flip-back delay is 750 ms; score penalizes moves and time.

## Options

- Grid sizes: 2x2, 4x4, 6x6.
- Themes: theme1, theme2 (placeholders generated if missing).
- Player name for high score entry.

## High Scores

Stored at `~/.memory-card-game/highscores.json`. Up to the top 10 entries are kept with moves, duration, and score.

Example entry:

```
[{"player":"Sample","timestamp":"2024-01-01T12:00:00Z","grid":"4x4","moves":12,"seconds":45,"score":9300}]
```

## Resources

Icons are loaded from `src/main/resources/icons/themeX/*.png`. If files are missing, the game generates simple placeholder images at runtime. A back-of-card image is expected at `icons/back.png` but also falls back to a generated placeholder when absent. An optional flip sound can be placed under `src/main/resources/sounds/flip.wav`.

## Architecture (MVC summary)

- Model: `GameModel` holds state, timing, scoring; `Card`, `Deck` manage card data.
- View: `MainWindow`, `MenuPanel`, `GamePanel`, `OptionsDialog` render UI.
- Controller: `GameController`, `MenuController` mediate user actions and model updates.

## Optional Extensions

- Add difficulty levels with adjusted scoring weights.
- Add local hot-seat multiplayer turns.
- Add richer flip animations with double buffering.
- Add localization via properties files (e.g., English + Spanish).

