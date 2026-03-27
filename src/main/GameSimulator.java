package main.engine;

import main.account.PlayerProfile;
import main.gameplay.WordRepository;
import main.gameplay.WordTarget;
import main.modes.ModeType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Terminal-based simulator for testing GameEngine logic.
 * Run from the project root directory so WordRepository can find CSV files.
 *
 * Usage: javac -d out $(find src/main -name "*.java") && java -cp out main.engine.GameSimulator
 */
public class GameSimulator {

    private static final double ESCAPE_TIME_SECONDS = 15.0;

    // Track when each target was spawned so we can auto-escape after ESCAPE_TIME_SECONDS
    private static Map<WordTarget, Long> spawnTimestamps = new HashMap<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("========================================");
        System.out.println("       KeyHunter - Terminal Simulator   ");
        System.out.println("========================================");
        System.out.println();
        System.out.println("Select game mode:");
        System.out.println("  1) NORMAL  - Level-based, 3 lives");
        System.out.println("  2) ENDLESS - No levels, survive as long as possible");
        System.out.println("  3) TIMED   - 60 seconds, type as many as you can");
        System.out.print("\nChoice (1/2/3): ");

        String choice = scanner.nextLine().trim();
        ModeType modeType;
        switch (choice) {
            case "2": modeType = ModeType.ENDLESS; break;
            case "3": modeType = ModeType.TIMED; break;
            default:  modeType = ModeType.NORMAL; break;
        }

        System.out.println("\nLoading words...");
        WordRepository repo = new WordRepository();
        GameEngine engine = new GameEngine(repo, null, null);
        engine.startNewSession(new PlayerProfile(), modeType, 1);

        // Force-spawn the first word immediately so the player has something to type
        engine.update(3.5);
        for (WordTarget t : engine.getActiveTargets()) {
            spawnTimestamps.put(t, System.currentTimeMillis());
        }

        System.out.println("Game started! Mode: " + modeType);
        System.out.println("Type the words as they appear. Press Enter after each input.");
        System.out.println("Type 'quit' to exit early.");
        System.out.println("Press Enter with no input to advance time (spawns more words).\n");

        long lastTickMs = System.currentTimeMillis();

        while (engine.getSession().getState() == GameState.RUNNING) {
            // Calculate delta time
            long now = System.currentTimeMillis();
            double deltaSeconds = (now - lastTickMs) / 1000.0;
            lastTickMs = now;

            // Track newly spawned targets
            List<WordTarget> beforeTargets = new ArrayList<>(engine.getActiveTargets());

            // Run engine update (spawns words, checks escapes, etc.)
            engine.update(deltaSeconds);

            // Record spawn time for any new targets
            for (WordTarget t : engine.getActiveTargets()) {
                if (!beforeTargets.contains(t) && !spawnTimestamps.containsKey(t)) {
                    spawnTimestamps.put(t, now);
                }
            }

            // Auto-escape targets that have been active too long
            for (WordTarget t : engine.getActiveTargets()) {
                Long spawnTime = spawnTimestamps.get(t);
                if (spawnTime != null && (now - spawnTime) / 1000.0 > ESCAPE_TIME_SECONDS) {
                    t.markEscaped();
                }
            }

            // Clean up timestamps for removed targets
            spawnTimestamps.keySet().retainAll(engine.getActiveTargets());

            // Check if game ended after update
            if (engine.getSession().getState() != GameState.RUNNING) break;

            // Display status
            printStatus(engine);

            // Read input
            System.out.print("Type: ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("quit")) {
                System.out.println("\nQuitting early...");
                break;
            }

            // Empty input = advance time to spawn more words
            if (input.isEmpty()) {
                engine.update(3.5);
                continue;
            }

            // Feed each character to the engine
            int scoreBefore = engine.getSession().getScore();
            int levelBefore = engine.getSession().getLevel();
            int livesBefore = engine.getSession().getLives();

            for (char c : input.toCharArray()) {
                engine.handleKeystroke(c);
            }

            // Report changes
            int scoreAfter = engine.getSession().getScore();
            int levelAfter = engine.getSession().getLevel();
            int livesAfter = engine.getSession().getLives();

            if (scoreAfter != scoreBefore) {
                System.out.println("  >> Score: " + scoreBefore + " -> " + scoreAfter);
            }
            if (levelAfter != levelBefore) {
                System.out.println("  >> LEVEL UP! " + levelBefore + " -> " + levelAfter);
            }
            if (livesAfter < livesBefore) {
                System.out.println("  >> Lost a life! Lives: " + livesAfter);
            }
            System.out.println();
        }

        // Game over — print results
        System.out.println("========================================");
        System.out.println("            GAME OVER                   ");
        System.out.println("========================================");

        RunResult result = engine.endSession();
        System.out.println("  Mode:      " + modeType);
        System.out.println("  Score:     " + result.getScore());
        System.out.printf("  WPM:       %.1f%n", result.getWpm());
        System.out.println("  Errors:    " + result.getErrors());
        System.out.println("  Level:     " + result.getLevelReached());
        System.out.printf("  Duration:  %.1f seconds%n", result.getDurationInSeconds() / 1000.0);

        // Accuracy — guard against division by zero bug in AccuracyTracker
        try {
            System.out.printf("  Accuracy:  %.1f%%%n", result.getAccuracyPercent());
        } catch (ArithmeticException e) {
            System.out.println("  Accuracy:  N/A (no keystrokes recorded)");
        }

        System.out.println("========================================");
        scanner.close();
    }

    private static void printStatus(GameEngine engine) {
        GameSession session = engine.getSession();
        String modeName = session.getModeType().name();

        System.out.println("--------------------------------------------------");
        System.out.printf("  %s | Level: %d | Score: %d | Lives: %d | Elapsed: %.0fs%n",
                modeName, session.getLevel(), session.getScore(), session.getLives(),
                session.getElapsedTime() / 1000.0);
        System.out.println("--------------------------------------------------");

        List<WordTarget> targets = engine.getActiveTargets();
        if (targets.isEmpty()) {
            System.out.println("  (no words on screen — waiting for spawn...)");
        } else {
            for (int i = 0; i < targets.size(); i++) {
                WordTarget t = targets.get(i);
                String word = t.getWord().getText();
                int progress = t.getProgressIndex();
                String difficulty = t.getWord().getDifficulty().name();

                // Build progress display: typed chars in brackets, remaining plain
                String typed = word.substring(0, progress);
                String remaining = word.substring(progress);
                String display;
                if (progress == 0) {
                    display = remaining;
                } else {
                    display = "[" + typed + "]" + remaining;
                }

                // Show time remaining before escape
                Long spawnTime = spawnTimestamps.get(t);
                String timeInfo = "";
                if (spawnTime != null) {
                    double ageSeconds = (System.currentTimeMillis() - spawnTime) / 1000.0;
                    double remaining_time = ESCAPE_TIME_SECONDS - ageSeconds;
                    if (remaining_time > 0) {
                        timeInfo = String.format("  (%.0fs left)", remaining_time);
                    } else {
                        timeInfo = "  (escaping!)";
                    }
                }

                System.out.printf("  [%d] %-25s %-8s%s%n", i + 1, display, difficulty, timeInfo);
            }
        }
        System.out.println();
    }
}
