# KeyHunter — Class & Function Plan

## Context

KeyHunter is a Duck Hunt-themed typing game for a CS 2212 group project. The architecture separates business logic from GUI. This plan details every class and function — what it does, what's done, and what needs fixing or building.

**Current file count:** 24 Java files (including 1 extra `Mode.java` not in the diagram)

---

## Enumerations (DONE — no changes needed)

### `GameState` — `src/main/engine/GameState.java` ✅ DONE
- `RUNNING`, `PAUSED`, `GAME_OVER`

### `ModeType` — `src/main/modes/ModeType.java` ✅ DONE
- `NORMAL`, `ENDLESS`, `TIMED`

### `Difficulty` — `src/main/modes/Difficulty.java` ✅ DONE
- `EASY`, `MEDIUM`, `HARD`

---

## Classes — Detailed Breakdown

---

### 1. `Word` — `src/main/gameplay/Word.java` ✅ DONE

Holds a word string and its difficulty level.

| Method | Purpose |
|--------|---------|
| `Word(String text, Difficulty difficulty)` | Constructor |
| `getText(): String` | Returns the word string |
| `getDifficulty(): Difficulty` | Returns difficulty |

**Status:** Fully implemented, no changes needed.

---

### 2. `WordRepository` — `src/main/gameplay/WordRepository.java` ✅ DONE

A dictionary of Word objects, loaded from CSV files. Separates words into three lists by difficulty.

| Field | Purpose |
|-------|---------|
| `easyWords: List<Word>` | Easy difficulty words |
| `mediumWords: List<Word>` | Medium difficulty words |
| `hardWords: List<Word>` | Hard difficulty words |
| `random: Random` | For random word selection |

| Method | Purpose |
|--------|---------|
| `WordRepository()` | Constructor — initializes empty lists and calls `init()` |
| `init(): void` | Loads words from three CSV files: `easy.csv`, `medium.csv`, `hard.csv` |
| `loadWords(String filePath, Difficulty difficulty): void` | Private helper — reads a CSV file, parses comma-separated words, creates Word objects and adds to the appropriate list |
| `getRandomWord(Difficulty diff): Word` | Returns a random Word from the list matching the given difficulty. Returns null if list is empty |

**Status:** Fully implemented. Loads from `src/main/gameplay/easy.csv`, `medium.csv`, `hard.csv`.

**Minor note:** The class diagram also shows `hasWords(Difficulty): boolean` — consider adding it. Also, `getRandomWord` returns `null` when list is empty rather than falling back to another difficulty — may want a fallback.

**Needs:** The CSV word files must exist at `src/main/gameplay/easy.csv`, `medium.csv`, `hard.csv`.

---

### 3. `WordTarget` — `src/main/gameplay/WordTarget.java` ✅ DONE

A word currently on screen that the player is typing. Tracks typing progress and whether it escaped.

| Field | Purpose |
|-------|---------|
| `word: Word` | The word to type |
| `progressIndex: int` | How many characters typed correctly so far |
| `speed: double` | How fast this target falls/moves |
| `escaped: boolean` | Whether it left the screen untyped |

| Method | Purpose |
|--------|---------|
| `WordTarget(Word word, double speed)` | Constructor — sets progressIndex=0, escaped=false |
| `getWord(): Word` | Returns the Word object |
| `getProgressIndex(): int` | Returns current typing progress |
| `getSpeed(): double` | Returns movement speed |
| `advanceProgress(): void` | Increments progressIndex by 1 (if not already complete) |
| `isCompleted(): boolean` | True if progressIndex >= word text length |
| `markEscaped(): void` | Sets escaped = true |
| `hasEscaped(): boolean` | Returns escaped flag |

**Status:** Fully implemented, no changes needed.

---

### 4. `TargetManager` — `src/main/gameplay/TargetManager.java` ⚠️ BROKEN — has syntax error

Manages all active WordTargets on screen — spawning, updating positions, removing completed/escaped ones.

**Current state:** Has fields and constructor/reset stubs declared, but file ends with a dangling `public` keyword causing a compile error. Also, `activeTargets` is declared as a single `WordTarget` instead of a `List<WordTarget>`.

| Field | Purpose |
|-------|---------|
| `activeTargets: List<WordTarget>` | Currently live targets on screen (fix: must be a List, not a single WordTarget) |
| `timeSinceLastSpawn: double` | Accumulator to control spawn rate |

| Method | Purpose | Status |
|--------|---------|--------|
| `TargetManager()` | Constructor — initializes empty list, timer to 0 | Stubbed (empty body) |
| `reset(): void` | Clears all targets and resets spawn timer | Stubbed (empty body) |
| `update(double deltaSeconds): void` | Called each frame/tick. Advances `timeSinceLastSpawn`. For each active target, check if it should be marked as escaped based on some position/time threshold. Remove escaped targets from the list | **Missing** |
| `spawnTarget(Word word, double speed): void` | Creates a new WordTarget from the given Word and speed, adds it to activeTargets | **Missing** |
| `removeTarget(WordTarget target): void` | Removes a specific target from the active list | **Missing** |
| `clearAll(): void` | Removes all active targets | **Missing** |
| `getActiveTargets(): List<WordTarget>` | Returns the current list of active targets (used by GUI to render them) | **Missing** |

**Fixes needed:**
1. Remove the dangling `public` keyword at end of file
2. Change `activeTargets` from `WordTarget` to `List<WordTarget>`
3. Implement all methods listed above

---

### 5. `GameMode` (Interface) — `src/main/modes/GameMode.java` ✅ DONE (needs additions)

Defines the contract for mode-specific rules. Already converted to an interface.

| Method | Status | Purpose |
|--------|--------|---------|
| `getType(): ModeType` | ✅ Present | Returns which mode this is |
| `getInitialLives(): int` | ✅ Present | How many lives the player starts with |
| `getDifficultyForLevel(): Difficulty` | ⚠️ Present but wrong signature | Should take `int level` parameter per class diagram: `getDifficultyForLevel(int level)` |
| `getSpawnRate(int level): double` | ❌ **Missing** | Seconds between target spawns at the given level — **must be added** |
| `onWordCorrect(GameSession session, Word word): void` | ✅ Present | Called when player completes a word |
| `onWordIncorrect(GameSession session, Word word): void` | ✅ Present | Called when player misses/escapes a word |
| `isSessionComplete(GameSession session): boolean` | ✅ Present | Returns true when the mode's end condition is met |

**Fixes needed:**
1. Add `getSpawnRate(int level): double` to the interface
2. Change `getDifficultyForLevel()` to `getDifficultyForLevel(int level)`

---

### 6. `NormalMode` — `src/main/modes/NormalMode.java` ⚠️ STUBBED — all methods throw UnsupportedOperationException

Implements `GameMode`. Level-based progression. Structure is in place but no logic implemented.

| Field | Purpose | Status |
|-------|---------|--------|
| `wordsClearedThisLevel: int` | Counter of words completed in current level | ✅ Declared |
| `wordsRequiredPerLevel: int` | How many words needed to advance | ✅ Declared |

| Method | Purpose | Status |
|--------|---------|--------|
| `NormalMode(int wordsRequiredPerLevel)` | Constructor | ⚠️ **Bug:** assigns param to `wordsClearedThisLevel` instead of `wordsRequiredPerLevel` |
| `getType()` | Returns `ModeType.NORMAL` | Throws UnsupportedOperationException |
| `getInitialLives()` | Returns a fixed number (e.g., 3 or 5) | Throws UnsupportedOperationException |
| `getDifficultyForLevel(int level)` | Maps level ranges to difficulty | Throws UnsupportedOperationException |
| `getSpawnRate(int level)` | Returns spawn interval — decreases as level increases | **Missing** (not in interface yet) |
| `onWordCorrect(session, word)` | Increments `wordsClearedThisLevel`. If reaches `wordsRequiredPerLevel`, advance level and reset counter | Throws UnsupportedOperationException |
| `onWordIncorrect(session, word)` | Calls `session.loseLife()` | Throws UnsupportedOperationException |
| `isSessionComplete(session)` | Returns `session.getLives() <= 0` | Throws UnsupportedOperationException |

**Fixes needed:**
1. Constructor: change `this.wordsClearedThisLevel = wordsRequiredPerLevel` to `this.wordsRequiredPerLevel = wordsRequiredPerLevel` and init `wordsClearedThisLevel = 0`
2. Remove duplicate methods with `Object` parameters (leftover artifacts)
3. Implement all methods with actual logic
4. Add `getSpawnRate(int level)` once interface is updated

---

### 7. `EndlessMode` — `src/main/modes/EndlessMode.java` ⚠️ STUBBED — all methods throw UnsupportedOperationException

Implements `GameMode`. Structure is in place but no logic implemented.

| Method | Purpose | Status |
|--------|---------|--------|
| `EndlessMode()` | Constructor | ✅ Present (empty body) |
| `getType()` | Returns `ModeType.ENDLESS` | ⚠️ Present but empty — no return statement |
| `getInitialLives()` | Returns starting lives (e.g., 3) | Throws UnsupportedOperationException |
| `getDifficultyForLevel(int level)` | Gradual difficulty scaling | Throws UnsupportedOperationException |
| `getSpawnRate(int level)` | Continuously decreasing spawn rate | **Missing** |
| `onWordCorrect(session, word)` | Periodically advance level | Throws UnsupportedOperationException |
| `onWordIncorrect(session, word)` | Calls `session.loseLife()` | Throws UnsupportedOperationException |
| `isSessionComplete(session)` | Returns `session.getLives() <= 0` | Throws UnsupportedOperationException |

**Fixes needed:**
1. `getType()` must return `ModeType.ENDLESS` (currently has no return)
2. Remove duplicate methods with `Object` parameters
3. Implement all methods with actual logic
4. Add `getSpawnRate(int level)` once interface is updated

---

### 8. `TimedMode` — `src/main/modes/TimedMode.java` ⚠️ STUBBED — all methods throw UnsupportedOperationException

Implements `GameMode`. Structure is in place but no logic implemented.

| Field | Purpose | Status |
|-------|---------|--------|
| `durationSeconds: int` | Total time allowed | ✅ Declared |

| Method | Purpose | Status |
|--------|---------|--------|
| `TimedMode(int durationSeconds)` | Constructor | ⚠️ **Bug:** doesn't assign param to field |
| `getType()` | Returns `ModeType.TIMED` | Throws UnsupportedOperationException |
| `getInitialLives()` | Returns Integer.MAX_VALUE (lives don't matter) | Throws UnsupportedOperationException |
| `getDifficultyForLevel(int level)` | Can scale or stay constant | Throws UnsupportedOperationException |
| `getSpawnRate(int level)` | Consistent or mildly scaling spawn rate | **Missing** |
| `onWordCorrect(session, word)` | Standard scoring, no level advancement | Throws UnsupportedOperationException |
| `onWordIncorrect(session, word)` | No life penalty | Throws UnsupportedOperationException |
| `isSessionComplete(session)` | Returns true when elapsed time >= durationSeconds × 1000 | ⚠️ Present but empty — no return statement |

**Fixes needed:**
1. Constructor must assign: `this.durationSeconds = durationSeconds`
2. `isSessionComplete()` must return a value (currently empty body)
3. Remove duplicate methods with `Object` parameters
4. Implement all methods with actual logic
5. Add `getSpawnRate(int level)` once interface is updated

---

### 9. `Mode` — `src/main/modes/Mode.java` ⚠️ EXTRA FILE — not in class diagram

This is an extra base class implementing `GameMode` that is **not in the class diagram**. It has a partial `onWordCorrect` implementation (awards `word.length * 10` points) and `isSessionComplete` delegates to `session.isOver()`. All other methods throw UnsupportedOperationException.

**Decision needed:** Either delete this file (not in the diagram) or repurpose it as an abstract base class that NormalMode/EndlessMode/TimedMode extend to share common logic. The class diagram does not include it, so it should probably be removed to match the spec.

---

### 10. `AccuracyTracker` — `src/main/engine/AccuracyTracker.java` ✅ DONE (minor bug)

Tracks per-character and per-word accuracy during a session.

| Field | Purpose |
|-------|---------|
| `typedChars: int` | Total characters typed |
| `correctChars: int` | Correctly typed characters |
| `errorCount: int` | Total errors |
| `wordsCorrect: int` | Words fully completed |

| Method | Purpose | Status |
|--------|---------|--------|
| `AccuracyTracker()` | Constructor — initializes all to 0 | ✅ Done |
| `reset(): void` | Resets all counters to 0 | ✅ Done |
| `recordKeystroke(char expected, char actual): void` | Tracks typing accuracy per character | ✅ Done |
| `recordWordCorrect(): void` | Increments wordsCorrect | ✅ Done |
| `recordWordIncorrect(): void` | Decrements wordsCorrect | ✅ Done |
| `getAccuracyPercent(): double` | Returns accuracy percentage | ⚠️ Bug |
| `getErrorCount(): int` | Returns error count | ✅ Done |

**Bug to fix:** `getAccuracyPercent()` does `100 * (double)(correctChars/typedChars)` — the cast is on the *result* of integer division, so it's still always 0 or 1. Must be `100.0 * correctChars / typedChars`. Also add a zero-check for `typedChars == 0` to avoid division by zero.

---

### 11. `ScoreManager` — `src/main/engine/ScoreManager.java` ✅ DONE (minor issues)

Calculates and applies score changes to the session.

| Field | Purpose |
|-------|---------|
| `pointsPerChar: int` | Base points awarded per character in a word |
| `mistakePenalty: int` | Points deducted per mistake |
| `doublePointsActive: boolean` | Whether double-points power-up is active |

| Method | Purpose | Status |
|--------|---------|--------|
| `ScoreManager(int, int, boolean)` | Constructor | ✅ Done (typo in param name) |
| `applyCorrectWord(GameSession, Word): void` | Awards points based on word length | ✅ Done but doesn't use doublePointsActive |
| `applyMistake(GameSession): void` | Deducts penalty from score | ✅ Done |
| `toggleDoublePoints(): void` | Flips doublePointsActive flag | ✅ Done |

**Fixes needed:**
1. Constructor parameter typo: `mistakePenaly` → `mistakePenalty`
2. `applyCorrectWord()` doesn't check `doublePointsActive` — should double points when active
3. Per class diagram, add: `reset()`, `activateDoublePoints()`, `deactivateDoublePoints()`

---

### 12. `GameSession` — `src/main/engine/GameSession.java` ✅ DONE

Tracks the state of one playthrough — score, lives, level, time. Temporary until the run ends.

| Method | Status |
|--------|--------|
| `GameSession(PlayerProfile, ModeType, int)` | ✅ Done |
| `addScore(int): void` | ✅ Done |
| `loseLife(): void` | ✅ Done |
| `gainLife(): void` | ✅ Done |
| `setState(GameState): void` | ✅ Done |
| `getState(): GameState` | ✅ Done |
| `advanceLevel(): void` | ✅ Done |
| `isOver(): boolean` | ✅ Done |
| `isOver(int threshold): boolean` | ✅ Done (extra overload, not in diagram) |
| `reset(): void` | ✅ Done |
| `getPlayer(): PlayerProfile` | ✅ Done |
| `getScore(): int` | ✅ Done |
| `getLives(): int` | ✅ Done |
| `getLevel(): int` | ✅ Done |
| `getModeType(): ModeType` | ✅ Done |
| `getTimeMili() / setTimeMili()` | ✅ Done |
| `getElapsedTime() / setElapsedTime()` | ✅ Done |
| `createRunResult(double, AccuracyTracker): RunResult` | ✅ Done |

**Note:** Initial lives hardcoded to 3. Should be set by GameEngine using `mode.getInitialLives()`.

**Status:** Fully implemented, no changes needed.

---

### 13. `RunResult` — `src/main/engine/RunResult.java` ⚠️ MOSTLY DONE

Immutable snapshot of a completed game run.

| Field | Purpose |
|-------|---------|
| `modeType: ModeType` | Which mode was played |
| `score: int` | Final score |
| `wpm: double` | Words per minute |
| `accuracyPercent: double` | Accuracy percentage |
| `errors: int` | Total errors |
| `durationSeconds: int` | How long the game lasted |
| `levelReached: int` | Highest level reached |

| Method | Status |
|--------|--------|
| `RunResult(ModeType, int, double, double, int, int, int)` | ⚠️ **Bug:** doesn't assign `accuracyPercent` |
| `getScore(): int` | ✅ Done |
| `getWpm(): double` | ✅ Done |
| `getAccuracyPercent(): double` | ✅ Done (but field is never set, so always 0.0) |

**Fixes needed:**
1. Constructor must add `this.accuracyPercent = accuracyPercent;` (currently missing)
2. Add missing getters: `getErrors()`, `getDurationSeconds()`, `getLevelReached()`, `getModeType()`

---

### 14. `GameEngine` — `src/main/engine/GameEngine.java` ⚠️ PARTIAL (core logic TODOs)

The main controller. Runs the gameplay loop, processes keystrokes, coordinates all other classes. Does NOT touch the GUI.

| Field | Purpose | Status |
|-------|---------|--------|
| `session: GameSession` | Current active session | ✅ Declared |
| `mode: GameMode` | Current mode implementation | ✅ Declared |
| `targetManager: TargetManager` | Manages active word targets | ✅ Declared |
| `scoreManager: ScoreManager` | Handles scoring | ✅ Declared |
| `accuracyTracker: AccuracyTracker` | Tracks typing accuracy | ✅ Declared |
| `wordRepository: WordRepository` | Source of words | ✅ Declared |
| `highScoreTable: HighScoreTable` | Leaderboard | ✅ Declared |
| `persistence: PersistenceService` | For saving data | ✅ Declared |

| Method | Purpose | Status |
|--------|---------|--------|
| `GameEngine(WordRepository, PersistenceService, HighScoreTable)` | Constructor — stores references, creates ScoreManager and AccuracyTracker with defaults | ⚠️ Partial — only stores 3 fields, doesn't create ScoreManager/AccuracyTracker/TargetManager |
| `startNewSession(PlayerProfile, ModeType, int): void` | Creates the appropriate GameMode based on ModeType. Creates GameSession. Sets lives from `mode.getInitialLives()`. Resets TargetManager and AccuracyTracker. Sets state to RUNNING | ⚠️ Partial — creates session but doesn't create GameMode, doesn't set lives from mode, doesn't reset anything |
| `handleKeystroke(char c): void` | **Core typing logic.** Iterate active targets. For each, check if next expected char matches `c`. If match: record keystroke, advance progress. If target complete: record word correct, award score, call `mode.onWordCorrect()`, remove target. Break after first match. If no match: record incorrect keystroke | ❌ TODO comment only |
| `update(double deltaSeconds): void` | **Called every frame/tick.** If state != RUNNING, return. Update elapsed time. Call `targetManager.update()`. Check for escaped targets and penalize. Check spawn timing using `mode.getSpawnRate(level)`. Check `mode.isSessionComplete()` | ⚠️ Only updates elapsed time — no target/spawn/escape logic |
| `pause(): void` | Sets session state to PAUSED | ❌ TODO comment only |
| `resume(): void` | Sets session state to RUNNING | ❌ TODO comment only |
| `endSession(): RunResult` | Calculate WPM. Build RunResult via `session.createRunResult()`. Update PlayerStats. Record in HighScoreTable. Save via PersistenceService. Return RunResult | ❌ Returns dummy RunResult |
| `saveProgress(): void` | Saves player data and high scores via PersistenceService | ❌ **Missing entirely** |
| `getSession(): GameSession` | Returns current session | ❌ **Missing entirely** |
| `getActiveTargets(): List<WordTarget>` | Delegates to `targetManager.getActiveTargets()` | ❌ **Missing entirely** |

**This is the most critical class to implement.**

---

### 15. `Settings` — `src/main/account/Settings.java` ✅ DONE

Stores user preferences.

| Field | Purpose |
|-------|---------|
| `volume: int` | Volume level (0–10 scale) |
| `musicEnabled: boolean` | Whether background music plays |
| `soundEffectsEnabled: boolean` | Whether SFX play |

| Method | Status |
|--------|--------|
| `Settings()` | ✅ Done — defaults: volume=5, music=true, sfx=true |
| `Settings(int, boolean, boolean)` | ✅ Done — parameterized constructor |
| `getVolume(): int` | ✅ Done |
| `setVolume(int): void` | ✅ Done — clamps 0–10 |
| `isMusicEnabled(): boolean` | ✅ Done |
| `setMusicEnabled(boolean): void` | ✅ Done |
| `isSoundEffectsEnabled(): boolean` | ✅ Done |
| `setSoundEffectsEnabled(boolean): void` | ✅ Done |

**Status:** Fully implemented, no changes needed.

---

### 16. `PlayerStats` — `src/main/account/PlayerStats.java` ⚠️ STUBBED

Tracks long-term statistics across multiple game sessions. Only has empty constructor and a stub `avgWPM()`.

| Field | Purpose |
|-------|---------|
| `avgWpm: double` | Running average WPM |
| `peakWpm: double` | Best WPM ever achieved |
| `accuracyPercentLifetime: double` | Lifetime accuracy average |
| `errorCountLifetime: int` | Total errors across all games |
| `highScore: int` | Best score ever |
| `highestLevel: int` | Highest level reached |
| `totalWordsCorrect: int` | Total words completed across all games |

| Method | Purpose | Status |
|--------|---------|--------|
| `PlayerStats()` | Constructor — initializes everything to 0 | ⚠️ Empty body — needs field declarations and initialization |
| `updateFromRunResult(RunResult): void` | Updates running averages and peaks from a completed run | ❌ Missing |
| `reset(): void` | Resets all stats to 0 | ❌ Missing |
| `getAvgWpm(): double` | Returns average WPM | ⚠️ Exists as `avgWPM()` returning 0.0 — rename and implement |
| `getPeakWpm(): double` | Returns peak WPM | ❌ Missing |
| `getHighScore(): int` | Returns high score | ❌ Missing |
| `getAccuracyPercent(): double` | Returns lifetime accuracy | ❌ Missing |

**Needs:** All fields declared and all methods implemented.

---

### 17. `PlayerProfile` — `src/main/account/PlayerProfile.java` ❌ EMPTY (class body is empty)

Represents a player account. Hub for their stats and settings.

| Field | Purpose |
|-------|---------|
| `username: String` | Login username |
| `password: String` | Login password |
| `stats: PlayerStats` | Long-term statistics (1:1) |
| `unlockedLevels: List<Integer>` | Which levels are unlocked |
| `settings: Settings` | User preferences (1:1) |

| Method | Purpose |
|--------|---------|
| `PlayerProfile(String username, String password)` | Constructor — creates new PlayerStats and Settings, initializes unlockedLevels with level 1 unlocked |
| `getUsername(): String` | Returns username |
| `setPassword(String newPassword): void` | Updates password |
| `getStats(): PlayerStats` | Returns the PlayerStats object |
| `unlockLevel(int level): void` | Adds level to unlockedLevels if not already there |
| `isLevelUnlocked(int level): boolean` | Returns whether the level is in unlockedLevels |
| `getSettings(): Settings` | Returns the Settings object |

**Needs:** Everything — fields and all methods.

---

### 18. `AccountManager` — `src/main/account/AccountManager.java` ❌ EMPTY (0 bytes)

Handles player account CRUD operations. Uses PersistenceService to load/save.

| Field | Purpose |
|-------|---------|
| `players: List<PlayerProfile>` | All loaded player profiles |
| `persistence: PersistenceService` | For loading/saving profiles |

| Method | Purpose |
|--------|---------|
| `AccountManager(PersistenceService persistence)` | Constructor — stores persistence reference, initializes empty player list |
| `loadAll(): void` | Loads all player profiles from disk via PersistenceService |
| `saveAll(): void` | Saves all player profiles to disk via PersistenceService |
| `login(String username, String password): PlayerProfile` | Finds profile by username, checks password, returns profile or null |
| `createAccount(String username, String password): void` | Creates a new PlayerProfile and adds to list. Error if username exists |
| `resetPassword(String username, String newPassword): void` | Finds profile by username and calls setPassword |
| `getAllPlayers(): List<PlayerProfile>` | Returns all profiles |
| `findPlayer(String username): PlayerProfile` | Finds and returns a profile by username, or null |
| `deleteAccount(String username): void` | Removes a profile from the list |

**Needs:** Everything — file is completely empty.

---

### 19. `PersistenceService` — `src/main/persistence/PersistenceService.java` ❌ STUB (empty class body)

Handles reading/writing data to local files.

| Field | Purpose |
|-------|---------|
| `playersFilePath: String` | Path to the players data file |
| `highScoreFilePath: String` | Path to the high scores data file |

| Method | Purpose |
|--------|---------|
| `PersistenceService(String playersFilePath, String highScoreFilePath)` | Constructor |
| `loadPlayers(): List<PlayerProfile>` | Reads the players file and deserializes. Returns empty list if file doesn't exist |
| `savePlayers(List<PlayerProfile>): void` | Serializes all profiles and writes to file |
| `loadHighScores(): HighScoreTable` | Reads high scores file. Returns empty table if file doesn't exist |
| `saveHighScores(HighScoreTable): void` | Serializes high score table and writes to file |

**Implementation note:** JSON (Gson or Jackson) is simplest. Alternatively use Java serialization or plain text.

---

### 20. `HighScoreEntry` — needs new file: `src/main/persistence/HighScoreEntry.java` ❌ DOES NOT EXIST

A single leaderboard entry.

| Field | Purpose |
|-------|---------|
| `username: String` | Who got the score |
| `score: int` | The score |
| `modeType: ModeType` | Which mode |
| `timestampMillis: long` | When it was achieved |

| Method | Purpose |
|--------|---------|
| `HighScoreEntry(String, int, ModeType, long)` | Constructor |
| `getUsername(): String` | Getter |
| `getScore(): int` | Getter |
| `getModeType(): ModeType` | Getter |
| `getTimestamp(): long` | Getter |

---

### 21. `HighScoreTable` — `src/main/persistence/HighScoreTable.java` ❌ STUB (empty class body)

Collection of high score entries, filterable by mode.

| Field | Purpose |
|-------|---------|
| `entries: List<HighScoreEntry>` | All high score entries |

| Method | Purpose |
|--------|---------|
| `HighScoreTable()` | Constructor — empty list |
| `record(ModeType, HighScoreEntry): void` | Adds an entry to the list |
| `getTop(ModeType, int limit): List<HighScoreEntry>` | Returns top N entries for a mode, sorted by score descending |
| `reset(): void` | Clears all entries |

---

### 22. `ParentalControlService` — `src/main/account/ParentalControlService.java` ❌ EMPTY (0 bytes)

Admin interface protected by a PIN. Allows managing student accounts and leaderboards.

| Field | Purpose |
|-------|---------|
| `pin: String` | The admin PIN |
| `accountManager: AccountManager` | Reference for account operations |
| `highScoreTable: HighScoreTable` | Reference for leaderboard operations |

| Method | Purpose |
|--------|---------|
| `ParentalControlService(String pin, AccountManager, HighScoreTable)` | Constructor |
| `verifyPin(String inputPin): boolean` | Returns true if inputPin matches the stored pin |
| `viewPlayerStats(String username): PlayerStats` | Looks up player via AccountManager, returns their stats |
| `createAccount(String username, String password): void` | Delegates to AccountManager.createAccount |
| `resetPassword(String username, String newPassword): void` | Delegates to AccountManager.resetPassword |
| `resetPlayerStats(String username): void` | Finds player, calls stats.reset() |
| `deleteAccount(String username): void` | Delegates to AccountManager.deleteAccount |
| `resetHighScores(): void` | Calls highScoreTable.reset() |

---

## Bugs & Corrections Summary

| # | File | Issue |
|---|------|-------|
| 1 | `AccuracyTracker.java` | `getAccuracyPercent()` — integer division inside cast: `(double)(correctChars/typedChars)` should be `(double)correctChars / typedChars`. Also needs zero-check |
| 2 | `ScoreManager.java` | Constructor param typo `mistakePenaly`. Also `applyCorrectWord()` ignores `doublePointsActive` |
| 3 | `RunResult.java` | Constructor missing `this.accuracyPercent = accuracyPercent;` — field is never assigned |
| 4 | `NormalMode.java` | Constructor assigns param to wrong field: `this.wordsClearedThisLevel = wordsRequiredPerLevel` should be `this.wordsRequiredPerLevel = wordsRequiredPerLevel` |
| 5 | `TimedMode.java` | Constructor doesn't assign `this.durationSeconds = durationSeconds` |
| 6 | `EndlessMode.java` | `getType()` has no return statement |
| 7 | `TimedMode.java` | `isSessionComplete()` has no return statement |
| 8 | `TargetManager.java` | Dangling `public` keyword causes compile error. `activeTargets` declared as single `WordTarget` instead of `List<WordTarget>` |
| 9 | `NormalMode/EndlessMode/TimedMode` | All three have duplicate methods accepting `Object` params alongside the correct `GameSession`/`Word` params — remove the `Object` versions |
| 10 | `GameMode.java` | Missing `getSpawnRate(int level)` method. `getDifficultyForLevel()` should take `int level` parameter |
| 11 | `Mode.java` | Extra file not in class diagram — should be deleted or its shared logic moved into the mode implementations |

---

## New Files Needed

- `src/main/persistence/HighScoreEntry.java` — Does not exist yet, must be created
- Word list CSV files at `src/main/gameplay/easy.csv`, `medium.csv`, `hard.csv` (if they don't already exist)

---

## Implementation Priority Order

1. **Bug fixes** — Fix compile errors first (TargetManager syntax, EndlessMode/TimedMode missing returns) so the project can compile
2. **GameMode interface** — Add `getSpawnRate(int level)`, fix `getDifficultyForLevel` signature
3. **TargetManager** — Fix and implement (needed for gameplay loop)
4. **NormalMode** — First mode to get the game playable
5. **GameEngine core logic** (`handleKeystroke`, `update`, `endSession`, `pause`, `resume`) — the main loop
6. **PlayerProfile + PlayerStats** — needed for sessions and saving
7. **EndlessMode + TimedMode** — additional modes
8. **HighScoreEntry + HighScoreTable** — leaderboard
9. **PersistenceService** — saving/loading
10. **AccountManager** — account management
11. **ParentalControlService** — admin features
12. **Delete Mode.java** — not in diagram, clean up
13. **Remaining bug fixes** (AccuracyTracker, ScoreManager, RunResult)

---

## Verification

- After fixing compile errors: verify project compiles cleanly
- After implementing TargetManager + GameEngine core: manually test the game loop — start a session, type characters, verify targets spawn, complete, and escape correctly
- After implementing modes: verify each mode's end condition (lives=0 for Normal/Endless, time expiry for Timed)
- After implementing persistence: verify save/load round-trip preserves all data
- After implementing HighScoreTable: verify scores are recorded and `getTop()` returns sorted results
