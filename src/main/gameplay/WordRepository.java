package main.gameplay;

import main.modes.Difficulty;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WordRepository {
    private List<Word> easyWords;
    private List<Word> mediumWords;
    private List<Word> hardWords;
    private Random random;

    public WordRepository() {
        this.easyWords = new ArrayList<>();
        this.mediumWords = new ArrayList<>();
        this.hardWords = new ArrayList<>();
        this.random = new Random();

        init();
    }

    private void init() {
        loadWords("src/main/gameplay/easy.csv", Difficulty.EASY);
        loadWords("src/main/gameplay/medium.csv", Difficulty.MEDIUM);
        loadWords("src/main/gameplay/hard.csv", Difficulty.HARD);
    }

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

    public Word getRandomWord(Difficulty diff) {
        List<Word> targetList;
        if (diff == Difficulty.EASY) targetList = easyWords;
        else if (diff == Difficulty.MEDIUM) targetList = mediumWords;
        else targetList = hardWords;

        if (targetList.isEmpty()) return null;
        return targetList.get(random.nextInt(targetList.size()));
    }
}
