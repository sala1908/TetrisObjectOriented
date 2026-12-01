# TetrisObjectOriented
A tetris clone coded in Java 25 (Swing) with a focus on object oriented design patterns.

## Run / test
```
./gradlew run
./gradlew test
```
(`gradlew.bat` on Windows.) Controls: arrows move/rotate/soft drop, Space hard drop, C hold piece, P pause, N new game.

## Tests
There are currently 6 test classes: ControllerTest, EventPublisherTest, BoardAndPieceTest, GameModelTest, SwingEventDispatchObserverTest, and GameBuilderTest (builds the real Swing game; skipped on headless machines).

## Features
- Start screen explaining scoring and controls; choose starting level, gravity (normal / high), piece mode (random / hell: only O and Z), color theme (Classic, Neon, Pastel, Retro green, with preview) and whether holding is allowed.
- Each level gets a new color scheme, with a one-second flash between old and new on level-up.
- Ghost piece, hold piece (C), and floating score popups on every lock (rumble on hard drop, small rumble on a long soft drop, wave on a Tetris).
- Dev menu (add score, jump to level) when run with `-Dtetris.debug=true` or under a debugger.


## Architecture
The model knows nothing about Swing. It publishes events; views subscribe.

| Package | Role |
|---|---|
| `tetris.event` | `GameEvent` (sealed records), `GameObserver`, `Subject`, `EventPublisher`, `GameListener` |
| `tetris.model` | `Board`, `Piece` + subclasses, `GameModel`, `GameControls`, `DebugControls`, strategy/factory interfaces |
| `tetris.view` | Swing panels (observers), `GameFrame`, `StartPanel`, `DevMenuBar`, `ColorScheme`s, EDT adapter |
| `tetris.controller` | `InputController`, `GameCommand`, `GameLoop`, `SpeedStrategy` |
| `tetris.app` | `GameBuilder` (composition root), `Game`, `Main` |

## Patterns
| Pattern | Where |
|---|---|
| Observer | `GameModel` (`Subject`) -> `BoardPanel`, `NextPiecePanel`, `HoldPanel`, `ScorePanel`, `GameLoop` via typed `GameListener` callbacks |
| Adapter | `SwingEventDispatchObserver` (any observer -> EDT); `InputController` (key presses -> `GameCommand`s) |
| Strategy | `PieceSource` (`RandomPieceSource`, `HellPieceSource`), `ScoringStrategy`, `SpeedStrategy` (`LevelSpeedStrategy`, `HighGravitySpeedStrategy`), `ColorScheme` / `ColorSchemeStrategy` |
| Factory | `PieceFactory` / `DefaultPieceFactory` |
| Builder | `GameBuilder` (fluent, every part replaceable) |
| Template Method | `Piece` (shape maths fixed, subclasses supply shape); `GamePanel` (fixed painting, `drawContent` hook); `PiecePreviewPanel` (shared by next/hold) |
| Polymorphism | `IPiece`..`LPiece` override `Piece`; panels/observers used through interfaces |
| Dependency injection | Constructor injection everywhere; objects are wired only in `GameBuilder` |
| Coding to abstractions | Views see `BoardView`, controllers see `GameControls`, model sees factory/strategy interfaces |

