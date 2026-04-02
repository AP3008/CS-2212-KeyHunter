package main.gameplay;

import java.util.ArrayList;
import java.util.List;

public class TargetManager {
    private List<WordTarget> activeTargets;
    private double timeSinceLastSpawn;

    public TargetManager() {
        this.activeTargets = new ArrayList<>();
        this.timeSinceLastSpawn = 0.0;
    }

    public void reset() {
        activeTargets.clear();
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

    public void resetSpawnTimer() {
        timeSinceLastSpawn = 0.0;
    }

    public void clearAll() {
        activeTargets.clear();
    }

    public List<WordTarget> getActiveTargets() {
        return activeTargets;
    }
}
