package server;

import game.*;
import game.GameState.GameMode;

import java.io.*;
import java.net.Socket;

public class GameSession implements Runnable {

    private Socket socket1, socket2;
    private BufferedReader in1, in2;
    private PrintWriter out1, out2;
    private String name1, name2;
    private GameMode mode;

    public GameSession(Socket s1, Socket s2) {
        this.socket1 = s1;
        this.socket2 = s2;
    }

    private static final ScoreManager scoreManager = new ScoreManager();
// static ca sa fie partajat intre toate sesiunile

    @Override
    public void run() {
        try {
            in1  = new BufferedReader(new InputStreamReader(socket1.getInputStream()));
            out1 = new PrintWriter(socket1.getOutputStream(), true);
            in2  = new BufferedReader(new InputStreamReader(socket2.getInputStream()));
            out2 = new PrintWriter(socket2.getOutputStream(), true);

            // Primeste JOIN:Nume:ModJoc de la ambii
            String msg1 = in1.readLine();  // ex: "JOIN:Alice:CLASSIC"
            String msg2 = in2.readLine();
            String[] p1 = msg1.split(":");
            String[] p2 = msg2.split(":");
            name1 = p1[1]; name2 = p2[1];
            // Modul e hotarat de primul jucator
            mode = parseMode(p1.length > 2 ? p1[2] : "CLASSIC");
            System.out.println("[DEBUG] Mod primit de la client: '" + (p1.length > 2 ? p1[2] : "nimic") + "' → parsed: " + mode);








            System.out.println("[Sesiune] " + name1 + " vs " + name2
                    + " | Mod: " + mode);

            // Porneste sesiunea corecta
            if (mode == GameMode.ULTIMATE) {
                runUltimate();
            } else {
                runClassicOrGomoku();
            }

        } catch (IOException e) {
            System.err.println("[Sesiune] Eroare: " + e.getMessage());
        } finally {
            try { socket1.close(); } catch (IOException ignored) {}
            try { socket2.close(); } catch (IOException ignored) {}
        }
    }

    // ── Joc clasic 3x3 sau Gomoku 15x15 ───────────────────────
    private void runClassicOrGomoku() throws IOException {
        boolean playAgain = true;

        while (playAgain) {
            Player p1 = new Player(name1, 'X');
            Player p2 = new Player(name2, 'O');
            GameState game = new GameState(p1, p2, mode);

            out1.println("GAME_START:X:" + name2 + ":" + mode.name());
            out2.println("GAME_START:O:" + name1 + ":" + mode.name());
            out1.println("YOUR_TURN");
            out2.println("WAIT");

            while (!game.isFinished()) {
                boolean isP1Turn = game.getCurrentPlayer().getSymbol() == 'X';
                BufferedReader curIn  = isP1Turn ? in1 : in2;
                PrintWriter    curOut = isP1Turn ? out1 : out2;
                PrintWriter    othOut = isP1Turn ? out2 : out1;

                String moveMsg = curIn.readLine();
                if (moveMsg == null) { othOut.println("OPPONENT_DISCONNECTED"); return; }

                String[] parts = moveMsg.replace("MOVE:", "").split(",");
                int row = Integer.parseInt(parts[0].trim());
                int col = Integer.parseInt(parts[1].trim());
                boolean valid = game.makeMove(row, col);

                if (!valid) {
                    curOut.println("INVALID_MOVE");
                    curOut.println("YOUR_TURN");
                    continue;
                }

                curOut.println("MY_MOVE:" + row + "," + col);
                othOut.println("OPPONENT_MOVE:" + row + "," + col);

                if (game.isFinished()) {
                    sendResult(game.getWinner(), p1, p2);
                } else {
                    curOut.println("WAIT");
                    othOut.println("YOUR_TURN");
                }
            }

            // ── Faza rematch ──────────────────────────────────────
            playAgain = handleRematch();
            if (playAgain) {
                System.out.println("[Sesiune] Rematch acceptat! Porneste joc nou.");
            }
        }
    }

    private void runUltimate() throws IOException {
        boolean playAgain = true;

        while (playAgain) {
            Player p1 = new Player(name1, 'X');
            Player p2 = new Player(name2, 'O');
            UltimateGameState game = new UltimateGameState(p1, p2);

            out1.println("GAME_START:X:" + name2 + ":ULTIMATE");
            out2.println("GAME_START:O:" + name1 + ":ULTIMATE");
            out1.println("YOUR_TURN");
            out2.println("WAIT");

            while (!game.isFinished()) {
                boolean isP1Turn = game.getCurrentPlayer().getSymbol() == 'X';
                BufferedReader curIn  = isP1Turn ? in1 : in2;
                PrintWriter    curOut = isP1Turn ? out1 : out2;
                PrintWriter    othOut = isP1Turn ? out2 : out1;

                String moveMsg = curIn.readLine();
                if (moveMsg == null) { othOut.println("OPPONENT_DISCONNECTED"); return; }

                if (!moveMsg.startsWith("UMOVE:")) continue;

                try {
                    String[] parts = moveMsg.replace("UMOVE:", "").split(",");
                    int br=Integer.parseInt(parts[0].trim()), bc=Integer.parseInt(parts[1].trim());
                    int sr=Integer.parseInt(parts[2].trim()), sc=Integer.parseInt(parts[3].trim());

                    boolean valid = game.makeMove(br, bc, sr, sc);
                    if (!valid) {
                        curOut.println("INVALID_MOVE");
                        curOut.println("YOUR_TURN");
                        continue;
                    }

                    String moveInfo = br+","+bc+","+sr+","+sc;
                    curOut.println("MY_UMOVE:" + moveInfo);
                    othOut.println("OPPONENT_UMOVE:" + moveInfo);

                    int nextR = game.getNextBigRow(), nextC = game.getNextBigCol();
                    out1.println("NEXT_BOARD:" + nextR + "," + nextC);
                    out2.println("NEXT_BOARD:" + nextR + "," + nextC);

                    char bigCell = game.getBigCell(br, bc);
                    if (bigCell != ' ') {
                        out1.println("BIG_CELL:" + br + "," + bc + "," + bigCell);
                        out2.println("BIG_CELL:" + br + "," + bc + "," + bigCell);
                    }

                    if (game.isFinished()) {
                        char w = game.getWinner();
                        String winMsg = (w == ' ') ? "DRAW" : "WIN:" + w;
                        out1.println(winMsg); out2.println(winMsg);
                        String scoreMsg = "SCORE:" + name1 + "=" + p1.getScore()
                                + ":" + name2 + "=" + p2.getScore();
                        out1.println(scoreMsg); out2.println(scoreMsg);
                    } else {
                        curOut.println("WAIT");
                        othOut.println("YOUR_TURN");
                    }
                } catch (Exception e) {
                    System.err.println("[Ultimate] Eroare: " + e.getMessage());
                }
            }

            // ── Faza rematch ──────────────────────────────────────
            playAgain = handleRematch();
        }
    }

    private boolean handleRematch() throws IOException {
        out1.println("REMATCH_REQUEST");
        out2.println("REMATCH_REQUEST");
        System.out.println("[Sesiune] Se asteapta raspuns rematch...");

        // Folosim array ca sa putem accesa din lambda
        final String[] responses = new String[2];
        final Object lock = new Object();

        // Citim raspunsul de la J1 intr-un fir separat
        Thread t1 = new Thread(() -> {
            try {
                responses[0] = in1.readLine();
            } catch (IOException e) {
                responses[0] = "REMATCH_NO";
            }
            synchronized (lock) { lock.notifyAll(); }
        });

        // Citim raspunsul de la J2 intr-un fir separat
        Thread t2 = new Thread(() -> {
            try {
                responses[1] = in2.readLine();
            } catch (IOException e) {
                responses[1] = "REMATCH_NO";
            }
            synchronized (lock) { lock.notifyAll(); }
        });

        t1.start();
        t2.start();

        // Asteptam ambele raspunsuri (max 60 secunde)
        synchronized (lock) {
            long deadline = System.currentTimeMillis() + 60_000;
            while ((responses[0] == null || responses[1] == null)
                    && System.currentTimeMillis() < deadline) {
                try { lock.wait(1000); } catch (InterruptedException ignored) {}
            }
        }

        // Daca nu au raspuns in timp — consideram NO
        if (responses[0] == null) responses[0] = "REMATCH_NO";
        if (responses[1] == null) responses[1] = "REMATCH_NO";

        System.out.println("[Sesiune] Rematch J1: " + responses[0]
                + " | J2: " + responses[1]);

        boolean bothYes = responses[0].equals("REMATCH_YES")
                && responses[1].equals("REMATCH_YES");

        if (bothYes) {
            out1.println("REMATCH_OK");
            out2.println("REMATCH_OK");
            return true;
        } else {
            out1.println("REMATCH_NO");
            out2.println("REMATCH_NO");
            return false;
        }
    }

    private void sendResult(Player winner, Player p1, Player p2) {
        // Salveaza scorul persistent
        if (winner != null) {
            scoreManager.recordWin(winner.getName());
        } else {
            scoreManager.recordDraw(p1.getName(), p2.getName());
        }

        String winMsg   = (winner != null) ? "WIN:" + winner.getSymbol() : "DRAW";
        String scoreMsg = "SCORE:" + name1 + "=" + scoreManager.getScore(name1)
                + ":" + name2 + "=" + scoreManager.getScore(name2);
        out1.println(winMsg);   out2.println(winMsg);
        out1.println(scoreMsg); out2.println(scoreMsg);

        // Afiseaza top scoruri in consola server
        System.out.println("[ScoreManager] Top scoruri:");
        scoreManager.getTopScores(5).forEach(e ->
                System.out.println("  " + e.getKey() + ": " + e.getValue()));
    }

    private GameMode parseMode(String s) {
        if (s == null) return GameMode.CLASSIC;
        switch (s.trim().toUpperCase()) {
            case "GOMOKU_15": return GameMode.GOMOKU_15;
            case "ULTIMATE":  return GameMode.ULTIMATE;
            default:          return GameMode.CLASSIC;
        }
    }
}