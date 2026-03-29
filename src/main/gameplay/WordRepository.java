package main.gameplay;

import main.modes.Difficulty;
import main.modes.WordBatchConfig;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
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

    public void init() {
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

    public Queue<Word> generateWordList(WordBatchConfig config) {
        int total = config.getCount();
        if (total <= 0) return new LinkedList<>();

        int easyCount = total * config.getEasyPercent() / 100;
        int hardCount = total * config.getHardPercent() / 100;
        int mediumCount = total - easyCount - hardCount;

        List<Word> result = new ArrayList<>();
        result.addAll(pickWords(easyWords, easyCount));
        result.addAll(pickWords(mediumWords, mediumCount));
        result.addAll(pickWords(hardWords, hardCount));

        if (result.isEmpty()) return new LinkedList<>();

        Collections.shuffle(result, random);
        eliminateConsecutiveDuplicates(result);

        return new LinkedList<>(result);
    }

    private List<Word> pickWords(List<Word> pool, int count) {
        if (count <= 0 || pool.isEmpty()) return new ArrayList<>();

        List<Word> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled, random);

        List<Word> picked = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            picked.add(shuffled.get(i % shuffled.size()));
        }
        return picked;
    }

    private void eliminateConsecutiveDuplicates(List<Word> list) {
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i).getText().equals(list.get(i - 1).getText())) {
                // Find a non-duplicate later in the list to swap with
                for (int j = i + 1; j < list.size(); j++) {
                    if (!list.get(j).getText().equals(list.get(i - 1).getText())) {
                        Collections.swap(list, i, j);
                        break;
                    }
                }
            }
        }
    }
}