# 🍬 Candy Crush Match-3 — Java Swing

A complete, playable Match-3 puzzle game built in Java Swing with clean
MVC architecture and full OOP design principles.

---

## Project Structure

```
CandyCrush/
├── src/
│   ├── Main.java                  ← Entry point (bootstraps MVC)
│   ├── model/
│   │   ├── Candy.java             ← Abstract base class for all candy types
│   │   ├── CandyTypes.java        ← 5 concrete subclasses + CandyFactory
│   │   ├── Cell.java              ← Wrapper for a grid position + candy
│   │   ├── Board.java             ← Core game logic (swap, match, gravity)
│   │   ├── Game.java              ← Top-level model façade
│   │   ├── PlayerMove.java        ← Value object for a swap move
│   │   └── ScoreManager.java      ← Score tracking and win/loss conditions
│   ├── view/
│   │   ├── BoardPanel.java        ← Swing panel that renders the 8×8 grid
│   │   ├── HUDPanel.java          ← Score/moves/status display + restart button
│   │   └── GameWindow.java        ← Main JFrame, assembles HUD + Board
│   └── controller/
│       └── InputHandler.java      ← MVC Controller, wires Model ↔ View
├── Makefile                       ← Unix/macOS build
├── compile_and_run.sh             ← Linux/macOS shell script
├── compile_and_run.bat            ← Windows batch script
└── README.md                      ← This file
```

---

## How to Run

### Prerequisites
- **JDK 17 or later** — [Download Adoptium](https://adoptium.net)

### Linux / macOS
```bash
chmod +x compile_and_run.sh
./compile_and_run.sh
```
Or with Make:
```bash
make run
```

### Windows
```
compile_and_run.bat
```

### Manual (any OS)
```bash
# 1. Compile (from the CandyCrush/ directory)
find src -name "*.java" | xargs javac -d out -sourcepath src

# 2. Run
java -cp out Main
```

---

## How to Play

1. **Click any candy** to select it (it glows yellow).
2. **Click an adjacent candy** to attempt a swap.
   - If the swap creates a match of 3+, it executes.
   - If not, the selection moves to the new cell.
3. **Score** by matching 3 or more same-colour candies in a row or column.
4. **Chain reactions** cascade automatically and award bonus points.
5. **Win** by reaching **1,000 points** within **30 moves**.
6. Click **↺ Restart** at any time to start over.

### Scoring
| Match length | Points |
|---|---|
| 3 | 30 |
| 4 | 60 (+20 bonus) |
| 5 | 90 (+40 bonus) |
| Chain ×2 | All points doubled |
| Chain ×3 | All points tripled |

---

## Architecture — MVC Pattern

```
┌──────────────┐    reads    ┌──────────────┐
│    VIEW       │◄────────────│    MODEL      │
│  BoardPanel   │             │  Game         │
│  HUDPanel     │             │  Board        │
│  GameWindow   │             │  ScoreManager │
└──────┬────────┘             └──────▲────────┘
       │  click events               │ makeMove()
       │                     ┌───────┴────────┐
       └────────────────────►│  CONTROLLER    │
                             │  InputHandler  │
                             └────────────────┘
```

- **Model** (`model/`) — all game rules, zero Swing imports.
- **View** (`view/`) — all rendering, zero game-rule logic.
- **Controller** (`controller/`) — translates UI events → model calls, then refreshes the view.

---

## Class Diagram (Text)

```
Candy  (abstract)
├── getColor() : Color     ← abstract
├── getType()  : String    ← abstract
├── matches(Candy) : bool
├── isSelected / setSelected
└── isMatched  / setMatched
    │
    ├── RedCandy    → color=#DC3232  type="Red"
    ├── BlueCandy   → color=#3278DC  type="Blue"
    ├── GreenCandy  → color=#32C864  type="Green"
    ├── YellowCandy → color=#F0C81E  type="Yellow"
    └── PurpleCandy → color=#A03CDC  type="Purple"

CandyFactory
└── create(int index) : Candy   ← factory method

Cell
├── row, col  (immutable)
├── candy     (mutable)
├── getCandy() / setCandy()
└── isEmpty()

Board
├── grid : Cell[8][8]
├── getCandyAt(r,c) / getCellAt(r,c)
├── areAdjacent(r1,c1,r2,c2) : bool
├── trySwap(r1,c1,r2,c2)     : bool
├── findMatches()             : List<List<Cell>>
├── processMatches()          : int   ← cascade loop
├── applyGravity()            (private)
├── refill()                  (private)
├── hasPossibleMove()         : bool
└── reset()

ScoreManager
├── score, movesUsed, chainDepth
├── addMatchScore(matchSize)
├── recordMove()
├── incrementChain() / resetChain()
├── isWon() / isOutOfMoves()
└── reset()

Game
├── board : Board
├── scoreManager : ScoreManager
├── state : {PLAYING, WON, LOST}
├── makeMove(r1,c1,r2,c2) : bool
└── restart()

PlayerMove  (value object)
└── row1, col1, row2, col2

──── View ────────────────────────────────────────

BoardPanel  extends JPanel
├── board : Board  (read-only reference)
├── selectedRow, selectedCol
├── CellClickListener  (interface → Controller)
└── paintComponent() : draws cells + candies

HUDPanel    extends JPanel
├── scoreLabel, movesLabel, messageLabel
├── restartButton : JButton
└── refresh(score, movesRemaining)

GameWindow
├── frame : JFrame
├── boardPanel, hudPanel
└── refresh()

──── Controller ──────────────────────────────────

InputHandler  implements CellClickListener
├── game : Game
├── window : GameWindow
├── firstRow, firstCol  (selection state)
└── onCellClicked(row, col)  ← two-click swap protocol
```

---

## Game Loop Logic (Step-by-Step)

```
Player clicks cell A
  └─ if nothing selected → select A, highlight, wait

Player clicks cell B
  └─ if B == A               → deselect
  └─ if B not adjacent to A  → move selection to B
  └─ if B adjacent to A      →
       Board.trySwap(A, B)
         swap candies A↔B
         findMatches()
         if no matches → swap back, return false
         else → return true
       if valid:
         board.processMatches():
           loop:
             findMatches()         — detect H+V runs ≥3
             removeMatches()       — null out matched cells
             scoreManager.addMatchScore() × chain multiplier
             applyGravity()        — drop surviving candies down
             refill()              — fill top with new randoms
             findMatches() again   — chain reaction check
           until no matches found
         scoreManager.recordMove()
         Controller refreshes HUD + repaints board
         if score ≥ 1000 → WON dialog
         if moves == 0   → LOST dialog
```

---

## OOP Design Principles Applied

| Principle | Where |
|---|---|
| **Encapsulation** | Board internals (grid, swap logic) hidden; Cell hides candy field; ScoreManager hides chain math |
| **Inheritance** | `RedCandy`, `BlueCandy`, … all extend `Candy` |
| **Polymorphism** | `Board` stores `Candy` references; calls `getColor()` / `getType()` without knowing concrete type; `CandyFactory.create()` returns the right subclass |
| **Abstraction** | `Candy` is abstract — you can never `new Candy()`; `CellClickListener` is a callback interface |
| **Factory Pattern** | `CandyFactory.create(int)` centralises object creation |
| **MVC** | Model has zero Swing imports; View has zero game-rule logic; Controller bridges the two |
| **Single Responsibility** | Each class has one job: `ScoreManager` only scores, `Board` only manages the grid, `InputHandler` only translates clicks |

---

## Extending the Game

- **Add a 6th candy type**: set `CandyFactory.TYPE_COUNT = 6` in `CandyTypes.java`.
- **Add special candies** (striped, wrapped): subclass `Candy`, override `getColor()` + `getType()`, add activation logic in `Board.removeMatches()`.
- **Add animations**: replace `boardPanel.repaint()` in the Controller with a `javax.swing.Timer`-based frame-by-frame renderer.
- **Levels**: add a `LevelConfig` class loaded from JSON; pass it to `Game` on construction.
