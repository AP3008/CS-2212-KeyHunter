package main.engine;
public class AccuracyTracker {

    private int typedChars; 
    private int correctChars; 
    private int errorCount; 
    private int wordsCorrect;

    public AccuracyTracker(){
        this.typedChars = 0; 
        this.correctChars = 0; 
        this.errorCount = 0; 
        this.wordsCorrect = 0; 
    }

    public void reset(){
        this.typedChars = 0; 
        this.correctChars = 0; 
        this.errorCount = 0; 
        this.wordsCorrect = 0; 
    }

    public void recordKeystroke(char expected, char actual){
        typedChars += 1; 
        if (expected == actual){
            correctChars += 1;
        } else {
            errorCount += 1;
        }
    }

    public double getAccuracyPercent(){
        if (typedChars == 0) return 0.0;
        return 100.0 * correctChars / typedChars;
    }

    public int getErrorCount(){
        return errorCount; 
    }

    public void recordWordCorrect(){
        wordsCorrect += 1; 
    }

    public void recordWordIncorrect(){
        // No-op: a missed/escaped word was never counted as correct,
        // so there is nothing to decrement.
    }

    public int getWordsCorrect(){
        return wordsCorrect;
    }
}