package main.gameplay;

import main.modes.Difficulty;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Loads and provides random {@link Word} objects from CSV resource files.
 *
 * <p>{@code WordRepository} reads three comma-separated value files at startup —
 * {@code easy.csv}, {@code medium.csv}, and {@code hard.csv} — and stores the
 * resulting {@link Word} instances in separate difficulty-keyed lists. At runtime,
 * {@link #getRandomWord(Difficulty)} is called by {@code GameEngine} (via
 * {@code TargetManager.spawnTarget()}) to produce the word that will be wrapped in
 * a new {@link WordTarget} and displayed on screen.
 *
 * @author
 */
public class WordRepository {

    /** Words loaded from {@code easy.csv}. */
    private List<Word> easyWords;

    /** Words loaded from {@code medium.csv}. */
    private List<Word> mediumWords;

    /** Words loaded from {@code hard.csv}. */
    private List<Word> hardWords;

    /** Random number generator used to select a word from the appropriate list. */
    private Random random;

    /**
     * Constructs a new {@code WordRepository} and immediately loads all word lists
     * from their respective CSV files by calling {@link #init()}.
     *
     * <p>Instantiated once by {@code GameEngine} and reused for the lifetime of the
     * game session.
     */
    public WordRepository() {
        this.easyWords = new ArrayList<>();
        this.mediumWords = new ArrayList<>();
        this.hardWords = new ArrayList<>();
        this.random = new Random();

        init();
    }

    /**
     * Initialises the repository by loading all three difficulty CSV files.
     *
     * <p>Called once from the constructor. Delegates to
     * {@link #loadWords(String, Difficulty)} for each difficulty level.
     */
    private void init() {
        loadWords("src/main/gameplay/easy.csv", Difficulty.EASY);
        loadWords("src/main/gameplay/medium.csv", Difficulty.MEDIUM);
        loadWords("src/main/gameplay/hard.csv", Difficulty.HARD);
    }

    /**
     * Parses a CSV file and populates the corresponding difficulty word list.
     *
     * <p>Each line of the file may contain multiple comma-separated tokens; each
     * non-empty token is trimmed and stored as a {@link Word} in the list that
     * matches {@code difficulty}.
     *
     * @param filePath   path to the CSV file relative to the project root
     *                   (e.g. {@code "src/main/gameplay/easy.csv"})
     * @param difficulty the {@link main.modes.Difficulty} level to assign to every
     *                   word read from this file
     * @throws RuntimeException if the file cannot be read or does not exist
     */
    private void loadWords(String filePath, Difficulty difficulty) {
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] tokens = line.split(",");
                for (int i = 0; i < tokens.length; i++) {
                    String wordText = tokens[i].trim();
                    if (!wordText.isEmpty()) {
                        Word word = new Word(wordText, difficulty);
                        if (difficulty == Difficulty.EASY) {
                            easyWords.add(word);
                        } else if (difficulty == Difficulty.MEDIUM) {
                            mediumWords.add(word);
                        } else if (difficulty == Difficulty.HARD) {
                            hardWords.add(word);
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error loading file: " + filePath, e);
        }
    }

    /**
     * Returns a randomly selected {@link Word} for the given difficulty level.
     *
     * <p>Called by {@code GameEngine} / {@code TargetManager.spawnTarget()} each
     * time a new target needs to be created. The returned {@code Word} is then
     * wrapped in a {@link WordTarget} and added to the active target list.
     *
     * @param diff the {@link main.modes.Difficulty} level of the word to retrieve
     * @return a randomly chosen {@link Word} from the matching list, or {@code null}
     *         if the list for the given difficulty is empty
     */
    public Word getRandomWord(Difficulty diff) {
        List<Word> targetList;
        if (diff == Difficulty.EASY) targetList = easyWords;
        else if (diff == Difficulty.MEDIUM) targetList = mediumWords;
        else targetList = hardWords;

        if (targetList.isEmpty()) return null;
        return targetList.get(random.nextInt(targetList.size()));
    }
}
