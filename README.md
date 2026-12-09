# Rush Hour NxM

Two-player command line sliding-block game (Programozási technológiák 2026 assignment).
The human drives car **A** out through the right edge, the computer drives car **B** out through the left edge.
Any car may be moved by either player.

## Build & run

Requirements: JDK 21, Maven 3.9+.

```
mvn clean install
java -jar target/rush-hour-1.0.0-jar-with-dependencies.jar [levelFile] [--no-color]
```

The level is read from `level.txt` (or the given file). If it is missing or invalid, a built-in 6x12 level is used.
Use `--no-color` on consoles that do not support ANSI colours.

Files created at runtime (ignored by git): `rushhour.log` (log), `rushhour-db.mv.db` (H2 high score database).
The database connection (url, user, password) is configured in `src/main/resources/application.properties`.
The coverage report is at `target/site/jacoco/index.html` after the build.

## Commands

| Command | Meaning | Allowed |
|---|---|---|
| `A R 2` | slide car A right 2 cells (directions `U`, `D`, `L`, `R`; distance defaults to 1); the computer answers | playing |
| `moves` | list every legal move | playing |
| `save file.txt` / `save file.xml` | save the game state (player, round, board) as text or XML | playing |
| `load file.xml` / `load file.txt` | load a saved game / board | always |
| `run moves.txt` | run the commands written in a text file, one per line (see `moves.txt`) | always |
| `new` | start again from the starting level | always |
| `scores` | high score table (H2 database) | always |
| `help`, `quit` | help, leave the program | always |

## Level file format

One line per row, `.` is an empty cell, a letter is a vehicle (length >= 2, straight line).
`A` and `B` are the hero cars and must be horizontal. Lines starting with `#` are comments;
optional `player=...` and `round=...` lines hold the rest of a saved game state.
The built-in level is in `src/main/resources/levels/default.txt`.
The board size comes from the file, so any N x M board works; try `level-5x8.txt` or `level-7x10.txt`:

```
java -jar target/rush-hour-1.0.0-jar-with-dependencies.jar level-7x10.txt
```

```
..C....D....
..C....D..E.
AA.F......E.
...F..G...BB
HHH...G..II.
......G.....
```

## Design

Follows the iterative "Fox and Hounds" design from the course:

| Package | Content |
|---|---|
| `model` | immutable value objects (`Position`, `Direction`, `Vehicle`, `Board`, `Move`, ...), `GamePhase`, mutable `GameState` |
| `service` | business logic: `MoveValidator` (every sliding rule, with clear error messages), `GameRules` (legal moves, applying moves, winner), `ComputerPlayer` (random AI) |
| `command` | Command pattern: abstract `Command` (regex syntax + allowed phases + `apply`), one class per command, `CommandRegistry` |
| `persistence` | text / XML files, JDBC high score repository |
| `ui` | `ConsoleView` (all input/output), `BoardRenderer`, `Ansi` colours |
| root | `Game` (engine loop, `start()`), `Main` (wiring only) |

Maven plugins: jar (main class), assembly (fat jar), checkstyle (fails on violation), JaCoCo (80% line coverage check).
