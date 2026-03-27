package main.modes;

public class WordBatchConfig {
    private final int count;
    private final int easyPercent;
    private final int mediumPercent;
    private final int hardPercent;

    public WordBatchConfig(int count, int easyPercent, int mediumPercent, int hardPercent) {
        this.count = count;
        this.easyPercent = easyPercent;
        this.mediumPercent = mediumPercent;
        this.hardPercent = hardPercent;
    }

    public int getCount() {
        return count;
    }

    public int getEasyPercent() {
        return easyPercent;
    }

    public int getMediumPercent() {
        return mediumPercent;
    }

    public int getHardPercent() {
        return hardPercent;
    }
}
