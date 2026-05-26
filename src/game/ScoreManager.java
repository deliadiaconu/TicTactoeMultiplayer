package game;

import java.io.*;
import java.util.*;

public class ScoreManager {

    private static final String FILE_PATH = "scores.txt";
    // Format fișier: "Nume:puncte" pe fiecare linie
    // Ex: Alice:7.5

    private Map<String, Double> scores;

    public ScoreManager() {
        scores = new HashMap<>();
        load();
    }

    public void recordWin(String winnerName) {
        scores.merge(winnerName, 1.0, Double::sum);
        save();
    }

    public void recordDraw(String p1Name, String p2Name) {
        scores.merge(p1Name, 0.5, Double::sum);
        scores.merge(p2Name, 0.5, Double::sum);
        save();
    }

    public double getScore(String name) {
        return scores.getOrDefault(name, 0.0);
    }

    // Returneaza top N jucatori sortati dupa scor
    public List<Map.Entry<String, Double>> getTopScores(int n) {
        return scores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .toList();
    }

    private void save() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (Map.Entry<String, Double> e : scores.entrySet()) {
                pw.println(e.getKey() + ":" + e.getValue());
            }
        } catch (IOException e) {
            System.err.println("[ScoreManager] Eroare salvare: " + e.getMessage());
        }
    }

    private void load() {
        File f = new File(FILE_PATH);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 2) {
                    try {
                        scores.put(parts[0].trim(),
                                Double.parseDouble(parts[1].trim()));
                    } catch (NumberFormatException ignored) {}
                }
            }
            System.out.println("[ScoreManager] Scoruri incarcate: " + scores);
        } catch (IOException e) {
            System.err.println("[ScoreManager] Eroare incarcare: " + e.getMessage());
        }
    }
}