package main.gameplay;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class TargetManager {
    private List<WordTarget> activeTargets;
    private double timeSinceLastSpawn;
    private Queue<Word> wordQueue;

    public TargetManager() {
        this.activeTargets = new ArrayList<>();
        this.timeSinceLastSpawn = 0.0;
        this.wordQueue = new LinkedList<>();
    }

    public void reset() {
        activeTargets.clear();
        wordQueue.clear();
        timeSinceLastSpawn = 0.0;
    }

    public void update(double deltaSeconds) {
        timeSinceLastSpawn += deltaSeconds;
        for (WordTarget target : activeTargets) {
            target.update(deltaSeconds);
        }
    }

    public double getTimeSinceLastSpawn() {
        return timeSinceLastSpawn;
    }

    public void spawnTarget(WordTarget target) {
        activeTargets.add(target);
        timeSinceLastSpawn = 0.0;
    }

    public void removeTarget(WordTarget target) {
        activeTargets.remove(target);
    }

    public void clearAll() {
        activeTargets.clear();
    }

    public List<WordTarget> getActiveTargets() {
        return activeTargets;
    }

    public void loadQueue(Queue<Word> words) {
        this.wordQueue = words;
    }

    public Word pollNextWord() {
        return wordQueue.poll();
    }

    public boolean isQueueEmpty() {
        return wordQueue.isEmpty();
    }

    public int getQueueSize() {
        return wordQueue.size();
    }
}
