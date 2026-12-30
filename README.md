# ICS4-Battlebots

Java Battlebots submission for ICS4U, centered on **ClaireBot** alongside earlier drafts and iterations developed during testing.

## Overview

- **Primary bot:** `ClaireBot` (latest/main iteration)
- **Iterations:** Multiple prior versions/experiments kept in the repository for comparison and rollback
- **Environment:** Java 

## How It Works

`ClaireBot` (v7) picks its action each frame inside `actionPlan()` using a fixed priority order:

1. **Bullet dodging**: Finds the nearest bullet; if it is within range (`< 100`), steps perpendicular to its travel direction. Near the arena edges, it also checks border-proximity thresholds to steer away from walls.
2. **Targeting & firing**: Measures horizontal/vertical alignment against the closest live bot (`helperBot.findClosest`) and fires when `shotOK` is true.
3. **Chasing & tombstone avoidance**: When not aligned, moves toward the closest live bot along the larger axis, calling `deadBotDetection()` to sidestep nearby dead bots.
4. **Proximity spacing**: If a live bot is inside `moveDist` (`30`), steps away to avoid collisions.
5. **Taunts & rendering**: When idle, decrements `messageCooldown`, sorts live bots with insertion sort (`distanceSorting()`) for `outgoingMessage()`, and renders `Tank_Sprite.png` in `draw()`.

*(Note: The proximity-avoidance branch at the end of `actionPlan()` is currently unreachable because the chasing block returns first whenever a target isn't aligned, and `outgoingMessage()` indexes `messageArray.get(0..2)` without checking size.)*

## Project Structure 

- `ClaireBot.java` - Main Battlebots implementation
- `V1ClaireBot.java` - `V6ClaireBot.java` - Earlier versions/prototypes of ClaireBot
- `.gitignore` - Excludes OS files, IDE metadata, build outputs, and archives 

## Usage

1. Run `arena.BattleBotArena` from your Java IDE (or compile and run it from the project root with the `arena` and `bots` packages on the classpath).
2. `ClaireBot` is already registered in `fullReset()` alongside the other active bots (`HumanBot`, `ChallengeBot`), with any remaining slots out of `17` filled automatically by `RandBot`.
3. To test an earlier iteration, replace `bots[1] = new ClaireBot();` in `BattleBotArena.java` with the version you want (e.g., `new V1ClaireBot()`-`new V7ClaireBot()`).
4. The arena launches in **Test Mode**—drag bots to verify movement, check exceptions and CPU time, then click the bottom bar to start the match.
5. During a match, click the **clock** to pause/view instant replay, scroll over the clock to change speed (`x1`-`x8`), and use the bottom-right buttons to toggle **Names**, **Scores**, **Teams**, and **Sounds**.