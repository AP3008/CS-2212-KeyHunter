// TODO: THIS FILE IS NOT NEEDED, DECIDE WITH GROUP

// package main.modes;

// import main.engine.GameSession;
// import main.gameplay.Word;

// public class Mode implements GameMode{

//     @Override
//     public ModeType getType() {
//         throw new UnsupportedOperationException("Not supported yet.");
//     }

//     @Override
//     public int getInitialLives() {
//         throw new UnsupportedOperationException("Not supported yet.");
//     }

//     @Override
//     public Difficulty getDifficultyForLevel() {
//         throw new UnsupportedOperationException("Not supported yet.");
//     }

//     @Override
//     public void onWordCorrect(GameSession session, Word word) {
//         session.addScore(word.getText().length() * 10);
//     }

//     @Override
//     public void onWordIncorrect(GameSession session, Word word) {
//         throw new UnsupportedOperationException("Not supported yet.");
//     }

//     @Override
//     public boolean isSessionComplete(GameSession session) {
//         return session.isOver();
//     }

// }