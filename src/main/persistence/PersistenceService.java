package main.persistence;

import main.account.PlayerProfile;
import main.account.PlayerStats;
import main.account.Settings;
import main.modes.ModeType;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles saving and loading player profiles and high scores to/from JSON files.
 * Uses only standard Java I/O (no external libraries).
 * @author Adam
 */
public class PersistenceService {
    /** Absolute path to the {@code players.json} file used to persist {@code PlayerProfile} data. */
    private String playersFilePath;

    /** Absolute path to the {@code highscores.json} file used to persist {@link HighScoreTable} data. */
    private String highScoresFilePath;

    /**
     * Constructs a {@code PersistenceService} targeting the given file paths.
     *
     * <p>Called by {@code AccountManager} and {@code ScreenManager} during
     * application startup to configure where player and high-score data are
     * stored on disk.  The files do not need to exist at construction time;
     * they are created on first save.</p>
     *
     * @param playersFilePath    absolute path to the JSON file that stores player profiles
     * @param highScoresFilePath absolute path to the JSON file that stores high scores
     */
    public PersistenceService(String playersFilePath, String highScoresFilePath) {
        this.playersFilePath = playersFilePath;
        this.highScoresFilePath = highScoresFilePath;
    }

// Reading in player profile

    /**
     * Loads all {@code PlayerProfile} objects from {@code players.json}.
     *
     * <p>Reads the file at {@code playersFilePath}, parses the top-level JSON array,
     * and delegates each object string to {@link #parsePlayerProfile(String)}.
     * Returns an empty list if the file does not exist, is empty, or contains no
     * valid objects.  Called by {@code AccountManager} on application startup to
     * restore all registered player accounts.</p>
     *
     * @return a mutable {@link List} of {@code PlayerProfile} instances; never
     *         {@code null}, may be empty
     */
    public List<PlayerProfile> loadPlayers() {
        List<PlayerProfile> players = new ArrayList<>();
        String json = readFile(playersFilePath);
        if (json == null || json.trim().isEmpty()) return players;

        // Parse the top-level JSON array of player objects
        json = json.trim();
        if (!json.startsWith("[")) return players;
        int closingBracket = json.lastIndexOf(']');
        if (closingBracket == -1) return players;
        json = json.substring(1, closingBracket).trim();
        if (json.isEmpty()) return players;

        List<String> objects = splitJsonObjects(json);
        for (String obj : objects) {
            PlayerProfile p = parsePlayerProfile(obj);
            if (p != null) players.add(p);
        }
        return players;
    }

    /**
     * Serializes and saves all {@code PlayerProfile} objects to {@code players.json}.
     *
     * <p>Converts each profile to a JSON object via {@link #playerProfileToJson(PlayerProfile)},
     * wraps the results in a JSON array, and atomically writes the result using a
     * temporary file to avoid data corruption.  Called by {@code AccountManager}
     * whenever player data changes (e.g. registration, login stats update, settings
     * change, or account deletion).</p>
     *
     * @param players the list of {@code PlayerProfile} instances to persist; must
     *                not be {@code null}, may be empty
     */
    public void savePlayers(List<PlayerProfile> players) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < players.size(); i++) {
            PlayerProfile p = players.get(i);
            sb.append(playerProfileToJson(p));
            if (i < players.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        writeFile(playersFilePath, sb.toString());
    }

// Loads in highscores

    /**
     * Loads the {@link HighScoreTable} from {@code highscores.json}.
     *
     * <p>Reads the file at {@code highScoresFilePath}, parses the top-level JSON array,
     * and delegates each object string to {@link #parseHighScoreEntry(String)}.
     * Each successfully parsed entry is inserted into a new {@link HighScoreTable} via
     * {@link HighScoreTable#record(ModeType, HighScoreEntry)}.  Returns an empty table
     * if the file does not exist, is empty, or contains no valid entries.
     * Called by {@code ScreenManager} on application startup.</p>
     *
     * @return a {@link HighScoreTable} populated with all persisted entries; never
     *         {@code null}
     */
    public HighScoreTable loadHighScores() {
        HighScoreTable table = new HighScoreTable();
        String json = readFile(highScoresFilePath);
        if (json == null || json.trim().isEmpty()) return table;

        json = json.trim();
        if (!json.startsWith("[")) return table;
        int closingBracket = json.lastIndexOf(']');
        if (closingBracket == -1) return table;
        json = json.substring(1, closingBracket).trim();
        if (json.isEmpty()) return table;

        List<String> objects = splitJsonObjects(json);
        for (String obj : objects) {
            HighScoreEntry entry = parseHighScoreEntry(obj);
            if (entry != null) table.record(entry.getModeType(), entry);
        }
        return table;
    }

    /**
     * Serializes and saves the entire {@link HighScoreTable} to {@code highscores.json}.
     *
     * <p>Retrieves all entries via {@link HighScoreTable#getAllEntries()}, converts
     * each to a JSON object via {@link #highScoreEntryToJson(HighScoreEntry)}, and
     * atomically writes the resulting JSON array using a temporary file.  Called by
     * {@code ScreenManager} after each game session and by {@code ResetHighScoresScreen}
     * after a reset.</p>
     *
     * @param table the {@link HighScoreTable} to persist; must not be {@code null}
     */
    public void saveHighScores(HighScoreTable table) {
        List<HighScoreEntry> entries = table.getAllEntries();
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < entries.size(); i++) {
            HighScoreEntry e = entries.get(i);
            sb.append(highScoreEntryToJson(e));
            if (i < entries.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        writeFile(highScoresFilePath, sb.toString());
    }

// Helper function so we can write the json.

    /**
     * Serializes a {@code PlayerProfile} — including its nested {@code PlayerStats},
     * unlocked levels, and {@code Settings} — into a JSON object string.
     *
     * <p>The produced string is embedded as an element of the top-level JSON array
     * written by {@link #savePlayers(List)}.  All string values are escaped via
     * {@link #escapeJson(String)}.</p>
     *
     * @param p the {@code PlayerProfile} to serialize; must not be {@code null}
     * @return a multi-line JSON object string representing the profile
     */
    private String playerProfileToJson(PlayerProfile p) {
        PlayerStats s = p.getStats();
        Settings st = p.getSettings();
        List<Integer> levels = p.getUnlockedLevels();

        StringBuilder sb = new StringBuilder();
        sb.append("  {\n");
        sb.append("    \"username\": \"").append(escapeJson(p.getUsername())).append("\",\n");
        sb.append("    \"password\": \"").append(escapeJson(p.getPassword())).append("\",\n");

        // Stats
        sb.append("    \"stats\": {\n");
        sb.append("      \"averageWPM\": ").append(s.getAverageWPM()).append(",\n");
        sb.append("      \"peakWPM\": ").append(s.getPeakWPM()).append(",\n");
        sb.append("      \"overallAccuracy\": ").append(s.getOverallAccuracy()).append(",\n");
        sb.append("      \"totalWordsCorrect\": ").append(s.getTotalWordsCorrect()).append(",\n");
        sb.append("      \"totalSessions\": ").append(s.getTotalSessions()).append(",\n");
        sb.append("      \"totalErrors\": ").append(s.getTotalErrors()).append(",\n");
        sb.append("      \"totalTimePlayed\": ").append(s.getTotalTimePlayed()).append(",\n");
        sb.append("      \"highScore\": ").append(s.getHighScore()).append(",\n");
        sb.append("      \"highScoreNormal\": ").append(s.getHighScoreNormal()).append(",\n");
        sb.append("      \"highScoreTimed\": ").append(s.getHighScoreTimed()).append(",\n");
        sb.append("      \"highScoreEndless\": ").append(s.getHighScoreEndless()).append(",\n");
        sb.append("      \"highestLevel\": ").append(s.getHighestLevel()).append("\n");
        sb.append("    },\n");

        // Unlocked levels
        sb.append("    \"unlockedLevels\": [");
        for (int i = 0; i < levels.size(); i++) {
            sb.append(levels.get(i));
            if (i < levels.size() - 1) sb.append(", ");
        }
        sb.append("],\n");

        // Settings
        sb.append("    \"settings\": {\n");
        sb.append("      \"volume\": ").append(st.getVolume()).append(",\n");
        sb.append("      \"musicEnabled\": ").append(st.isMusicEnabled()).append(",\n");
        sb.append("      \"soundEffectsEnabled\": ").append(st.isSoundEffectsEnabled()).append("\n");
        sb.append("    }\n");

        sb.append("  }");
        return sb.toString();
    }

    /**
     * Serializes a {@link HighScoreEntry} into a JSON object string.
     *
     * <p>The produced string is embedded as an element of the top-level JSON array
     * written by {@link #saveHighScores(HighScoreTable)}.  The {@link ModeType} is
     * stored as its enum name via {@code ModeType.name()} and the username is
     * escaped via {@link #escapeJson(String)}.</p>
     *
     * @param e the {@link HighScoreEntry} to serialize; must not be {@code null}
     * @return a multi-line JSON object string representing the entry
     */
    private String highScoreEntryToJson(HighScoreEntry e) {
        StringBuilder sb = new StringBuilder();
        sb.append("  {\n");
        sb.append("    \"username\": \"").append(escapeJson(e.getUsername())).append("\",\n");
        sb.append("    \"score\": ").append(e.getScore()).append(",\n");
        sb.append("    \"modeType\": \"").append(e.getModeType().name()).append("\",\n");
        sb.append("    \"timestampMillis\": ").append(e.getTimestampMillis()).append("\n");
        sb.append("  }");
        return sb.toString();
    }

 // Private helpers to parse json

    /**
     * Parses a JSON object string into a {@code PlayerProfile}.
     *
     * <p>Extracts username and password via {@link #getJsonString(String, String)},
     * then optionally parses the nested {@code stats}, {@code unlockedLevels}, and
     * {@code settings} objects.  Returns {@code null} if either username or password
     * is missing.  Called by {@link #loadPlayers()} for each object in
     * {@code players.json}.</p>
     *
     * @param json a JSON object string representing a single player record
     * @return a fully populated {@code PlayerProfile}, or {@code null} if the JSON
     *         is missing required fields
     */
    private PlayerProfile parsePlayerProfile(String json) {
        String username = getJsonString(json, "username");
        String password = getJsonString(json, "password");
        if (username == null || password == null) return null;

        PlayerProfile p = new PlayerProfile(username, password);

        // Parse stats
        String statsJson = getJsonObject(json, "stats");
        if (statsJson != null) {
            PlayerStats stats = p.getStats();
            stats.setAverageWPM(getJsonDouble(statsJson, "averageWPM"));
            stats.setPeakWPM(getJsonDouble(statsJson, "peakWPM"));
            stats.setOverallAccuracy(getJsonDouble(statsJson, "overallAccuracy"));
            stats.setTotalWordsCorrect(getJsonInt(statsJson, "totalWordsCorrect"));
            stats.setTotalSessions(getJsonInt(statsJson, "totalSessions"));
            stats.setTotalErrors(getJsonInt(statsJson, "totalErrors"));
            stats.setTotalTimePlayed(getJsonLong(statsJson, "totalTimePlayed"));
            stats.setHighScore(getJsonInt(statsJson, "highScore"));
            stats.setHighScoreNormal(getJsonInt(statsJson, "highScoreNormal"));
            stats.setHighScoreTimed(getJsonInt(statsJson, "highScoreTimed"));
            stats.setHighScoreEndless(getJsonInt(statsJson, "highScoreEndless"));
            stats.setHighestLevel(getJsonInt(statsJson, "highestLevel"));
        }

        // Parse unlocked levels
        String levelsJson = getJsonArray(json, "unlockedLevels");
        if (levelsJson != null) {
            List<Integer> levels = new ArrayList<>();
            String[] parts = levelsJson.split(",");
            for (String part : parts) {
                part = part.trim();
                if (!part.isEmpty()) {
                    levels.add(Integer.parseInt(part));
                }
            }
            p.setUnlockedLevels(levels);
        }

        // Parse settings
        String settingsJson = getJsonObject(json, "settings");
        if (settingsJson != null) {
            int volume = getJsonInt(settingsJson, "volume");
            boolean music = getJsonBoolean(settingsJson, "musicEnabled");
            boolean sfx = getJsonBoolean(settingsJson, "soundEffectsEnabled");
            p.setSettings(new Settings(volume, music, sfx));
        }

        return p;
    }

    /**
     * Parses a JSON object string into a {@link HighScoreEntry}.
     *
     * <p>Extracts {@code username}, {@code score}, {@code modeType}, and
     * {@code timestampMillis} using the appropriate typed getter helpers.  If
     * {@code username} or {@code modeType} are missing, or if the mode string does
     * not match a known {@link ModeType} enum constant, the method returns
     * {@code null} and logs a warning.  Called by {@link #loadHighScores()} for
     * each object in {@code highscores.json}.</p>
     *
     * @param json a JSON object string representing a single high score record
     * @return a {@link HighScoreEntry}, or {@code null} if required fields are
     *         absent or the mode type is unrecognized
     */
    private HighScoreEntry parseHighScoreEntry(String json) {
        String username = getJsonString(json, "username");
        int score = getJsonInt(json, "score");
        String modeStr = getJsonString(json, "modeType");
        long timestamp = getJsonLong(json, "timestampMillis");

        if (username == null || modeStr == null) return null;
        ModeType modeType;
        try {
            modeType = ModeType.valueOf(modeStr);
        } catch (IllegalArgumentException e) {
            System.err.println("Unknown mode type: " + modeStr + " - skipping entry");
            return null;
        }

        return new HighScoreEntry(username, score, modeType, timestamp);
    }


    /**
     * Extracts a JSON string value for the given key from a JSON object string.
     *
     * <p>Handles backslash escape sequences ({@code \\} and {@code \"}) inside the
     * value by delegating to {@link #unescapeJson(String)}.  Returns {@code null}
     * if the key is not found or the value is not properly quoted.</p>
     *
     * @param json the JSON object string to search within
     * @param key  the JSON key whose string value should be extracted
     * @return the unescaped string value, or {@code null} if not found or malformed
     */
    private String getJsonString(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx == -1) return null;
        int colon = json.indexOf(':', idx + search.length());
        if (colon == -1) return null;
        int start = json.indexOf('"', colon + 1);
        if (start == -1) return null;
        int end = start + 1;
        while (end < json.length()) {
            char ch = json.charAt(end);
            if (ch == '\\') { end += 2; continue; }
            if (ch == '"') break;
            end++;
        }
        if (end >= json.length()) return null;
        return unescapeJson(json.substring(start + 1, end));
    }

    /**
     * Extracts a JSON integer value for the given key from a JSON object string.
     *
     * <p>Delegates raw value extraction to {@link #getJsonRawValue(String, String)}
     * and parses the result with {@link Integer#parseInt(String)}.  Returns {@code 0}
     * if the key is absent or the value cannot be parsed as an integer.</p>
     *
     * @param json the JSON object string to search within
     * @param key  the JSON key whose integer value should be extracted
     * @return the parsed integer value, or {@code 0} on failure
     */
    private int getJsonInt(String json, String key) {
        String val = getJsonRawValue(json, key);
        if (val == null) return 0;
        try { return Integer.parseInt(val); }
        catch (NumberFormatException e) { return 0; }
    }

    /**
     * Extracts a JSON long value for the given key from a JSON object string.
     *
     * <p>Delegates raw value extraction to {@link #getJsonRawValue(String, String)}
     * and parses the result with {@link Long#parseLong(String)}.  Returns {@code 0L}
     * if the key is absent or the value cannot be parsed as a long.  Used primarily
     * for the {@code timestampMillis} field of {@link HighScoreEntry} and the
     * {@code totalTimePlayed} field of {@code PlayerStats}.</p>
     *
     * @param json the JSON object string to search within
     * @param key  the JSON key whose long value should be extracted
     * @return the parsed long value, or {@code 0L} on failure
     */
    private long getJsonLong(String json, String key) {
        String val = getJsonRawValue(json, key);
        if (val == null) return 0L;
        try { return Long.parseLong(val); }
        catch (NumberFormatException e) { return 0L; }
    }

    /**
     * Extracts a JSON double value for the given key from a JSON object string.
     *
     * <p>Delegates raw value extraction to {@link #getJsonRawValue(String, String)}
     * and parses the result with {@link Double#parseDouble(String)}.  Returns
     * {@code 0.0} if the key is absent or the value cannot be parsed as a double.
     * Used for floating-point {@code PlayerStats} fields such as
     * {@code averageWPM} and {@code overallAccuracy}.</p>
     *
     * @param json the JSON object string to search within
     * @param key  the JSON key whose double value should be extracted
     * @return the parsed double value, or {@code 0.0} on failure
     */
    private double getJsonDouble(String json, String key) {
        String val = getJsonRawValue(json, key);
        if (val == null) return 0.0;
        try { return Double.parseDouble(val); }
        catch (NumberFormatException e) { return 0.0; }
    }

    /**
     * Extracts a JSON boolean value for the given key from a JSON object string.
     *
     * <p>Delegates raw value extraction to {@link #getJsonRawValue(String, String)}
     * and parses the result with {@link Boolean#parseBoolean(String)}.  Returns
     * {@code false} if the key is absent.  Used for {@code Settings} fields such
     * as {@code musicEnabled} and {@code soundEffectsEnabled}.</p>
     *
     * @param json the JSON object string to search within
     * @param key  the JSON key whose boolean value should be extracted
     * @return the parsed boolean value, or {@code false} if the key is not found
     */
    private boolean getJsonBoolean(String json, String key) {
        String val = getJsonRawValue(json, key);
        if (val == null) return false;
        return Boolean.parseBoolean(val);
    }

    /**
     * Extracts the raw (unparsed) value string for the given key from a JSON object string.
     *
     * <p>Locates the key, advances past the colon delimiter, and reads characters
     * until a value terminator ({@code ,}, {@code }}, {@code ]}, or newline) is
     * encountered.  The returned string is trimmed but not further interpreted;
     * callers such as {@link #getJsonInt(String, String)} are responsible for type
     * conversion.  Returns {@code null} if the key is not found.</p>
     *
     * @param json the JSON object string to search within
     * @param key  the JSON key whose raw value string should be extracted
     * @return the trimmed raw value string, or {@code null} if the key is absent
     */
    private String getJsonRawValue(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx == -1) return null;
        int colon = json.indexOf(':', idx + search.length());
        if (colon == -1) return null;
        int start = colon + 1;
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) start++;
        int end = start;
        while (end < json.length()) {
            char c = json.charAt(end);
            if (c == ',' || c == '}' || c == ']' || c == '\n') break;
            end++;
        }
        return json.substring(start, end).trim();
    }

    /**
     * Extracts a nested JSON object string (including braces) for the given key.
     *
     * <p>Uses brace-depth tracking to correctly handle nested objects.  Returns
     * {@code null} if the key is not found or no opening brace follows it.  Used
     * by {@link #parsePlayerProfile(String)} to extract the {@code stats} and
     * {@code settings} sub-objects before passing them to their respective typed
     * getters.</p>
     *
     * @param json the JSON object string to search within
     * @param key  the JSON key whose object value should be extracted
     * @return the full JSON object substring (including surrounding braces), or
     *         {@code null} if not found
     */
    private String getJsonObject(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx == -1) return null;
        int braceStart = json.indexOf('{', idx + search.length());
        if (braceStart == -1) return null;
        int depth = 0;
        for (int i = braceStart; i < json.length(); i++) {
            if (json.charAt(i) == '{') depth++;
            else if (json.charAt(i) == '}') depth--;
            if (depth == 0) return json.substring(braceStart, i + 1);
        }
        return null;
    }

    /**
     * Extracts the inner content of a JSON array for the given key (without brackets).
     *
     * <p>Locates the opening {@code [} that follows the key and returns the substring
     * up to the matching {@code ]}, trimmed.  Only handles flat (non-nested) arrays.
     * Used by {@link #parsePlayerProfile(String)} to extract the {@code unlockedLevels}
     * integer list.</p>
     *
     * @param json the JSON object string to search within
     * @param key  the JSON key whose array content should be extracted
     * @return the trimmed inner content of the array (without {@code [} and {@code ]}),
     *         or {@code null} if the key or array delimiters are not found
     */
    private String getJsonArray(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx == -1) return null;
        int bracketStart = json.indexOf('[', idx + search.length());
        if (bracketStart == -1) return null;
        int bracketEnd = json.indexOf(']', bracketStart);
        if (bracketEnd == -1) return null;
        return json.substring(bracketStart + 1, bracketEnd).trim();
    }

    /**
     * Splits a JSON string (contents between outer [ ]) into individual object strings.
     */
    private List<String> splitJsonObjects(String json) {
        List<String> objects = new ArrayList<>();
        int depth = 0;
        int start = -1;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start != -1) {
                    objects.add(json.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return objects;
    }

    /**
     * Escapes backslashes and double-quote characters in a string for safe JSON embedding.
     *
     * <p>Replaces {@code \} with {@code \\} and {@code "} with {@code \"}.  Called
     * by {@link #playerProfileToJson(PlayerProfile)} and
     * {@link #highScoreEntryToJson(HighScoreEntry)} for all string field values.</p>
     *
     * @param s the string to escape; if {@code null}, returns an empty string
     * @return the escaped string, or {@code ""} if {@code s} is {@code null}
     */
    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    /**
     * Reverses JSON escape sequences in a string read from a JSON file.
     *
     * <p>Replaces {@code \\} with {@code \} and {@code \"} with {@code "}.  Called
     * by {@link #getJsonString(String, String)} after extracting a quoted value from
     * the raw JSON text.</p>
     *
     * @param s the string to unescape; if {@code null}, returns an empty string
     * @return the unescaped string, or {@code ""} if {@code s} is {@code null}
     */
    private String unescapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\\\", "\\").replace("\\\"", "\"");
    }

// Reading / Writing File functions

    /**
     * Reads the entire contents of a file as a single string.
     *
     * <p>Returns {@code null} if the file does not exist or an {@link java.io.IOException}
     * occurs during reading, logging the error to {@code System.err}.  Called by
     * {@link #loadPlayers()} and {@link #loadHighScores()} to read the raw JSON
     * text before parsing.</p>
     *
     * @param path the absolute file path to read
     * @return the file contents as a string with newline separators, or {@code null}
     *         if the file does not exist or cannot be read
     */
    private String readFile(String path) {
        File file = new File(path);
        if (!file.exists()) return null;
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + path + " - " + e.getMessage());
            return null;
        }
        return sb.toString();
    }

    /**
     * Atomically writes a string to a file using a temporary file as an intermediary.
     *
     * <p>The content is first written to {@code <path>.tmp}; on success the temp
     * file is moved over the target path using
     * {@link java.nio.file.Files#move(java.nio.file.Path, java.nio.file.Path, java.nio.file.CopyOption...)}
     * with {@link java.nio.file.StandardCopyOption#REPLACE_EXISTING}, which ensures
     * the target file is never left in a partially-written state.  Any missing parent
     * directories are created automatically.  Errors are logged to {@code System.err}.
     * Called by {@link #savePlayers(List)} and {@link #saveHighScores(HighScoreTable)}.</p>
     *
     * @param path    the absolute file path to write to
     * @param content the string content to write; written in its entirety
     */
    private void writeFile(String path, String content) {
        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) {
                System.err.println("Failed to create directory: " + parent.getAbsolutePath());
                return;
            }
        }
        File tmpFile = new File(path + ".tmp");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tmpFile))) {
            writer.write(content);
        } catch (IOException e) {
            System.err.println("Error writing file: " + path + " - " + e.getMessage());
            return;
        }
        try {
            Files.move(tmpFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Error moving temp file: " + path + " - " + e.getMessage());
        }
    }
}
