# TetrisObjectOriented
A tetris clone coded in Java 25 (Swing) with a focus on object oriented design patterns.

## Run / test
```
./gradlew run
./gradlew test
```
(`gradlew.bat` on Windows.) Controls: arrows move/rotate/soft drop, Space hard drop, P pause, N new game.

## Tests
There are currently 4 tests, ControllerTest, EventPublisherTest, BoardAndPieceTest, GameModelTest, and SwingEventDispatchObserverTest. 

## Architecture
The model knows nothing about Swing. It publishes events; views subscribe.

| Package | Role |
|---|---|
| `tetris.event` | `GameEvent` (sealed records), `GameObserver`, `Subject`, `EventPublisher`, `GameListener` |
| `tetris.model` | `Board`, `Piece` + subclasses, `GameModel`, `GameControls`, strategy/factory interfaces |
| `tetris.view` | Swing panels (observers), `GameFrame`, `ColorScheme`, EDT adapter |
| `tetris.controller` | `InputController`, `GameCommand`, `GameLoop`, `SpeedStrategy` |
| `tetris.app` | `GameBuilder` (composition root), `Game`, `Main` |

## Patterns
| Pattern | Where |
|---|---|
| Observer | `GameModel` (`Subject`) -> `BoardPanel`, `NextPiecePanel`, `ScorePanel`, `GameLoop` via typed `GameListener` callbacks |
| Adapter | `SwingEventDispatchObserver` (any observer -> EDT); `InputController` (key presses -> `GameCommand`s) |
| Strategy | `PieceSource`, `ScoringStrategy`, `SpeedStrategy`, `ColorScheme` |
| Factory | `PieceFactory` / `DefaultPieceFactory` |
| Builder | `GameBuilder` (fluent, every part replaceable) |
| Template Method | `Piece` (shape maths fixed, subclasses supply shape); `GamePanel` (fixed painting, `drawContent` hook) |
| Polymorphism | `IPiece`..`LPiece` override `Piece`; panels/observers used through interfaces |
| Dependency injection | Constructor injection everywhere; objects are wired only in `GameBuilder` |
| Coding to abstractions | Views see `BoardView`, controllers see `GameControls`, model sees factory/strategy interfaces |

