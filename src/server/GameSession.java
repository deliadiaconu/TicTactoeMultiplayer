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
            if (moveMsg == null) { othOut.println("OPPONENT_DISCONNECTED"); break; }

            String[] parts = moveMsg.replace("MOVE:", "").split(",");
            int row = Integer.parseInt(parts[0].trim());
            int col = Integer.parseInt(parts[1].trim());
            boolean valid = game.makeMove(row, col);

            if (!valid) {
                curOut.println("INVALID_MOVE");
                curOut.println("YOUR_TURN");
                continue;
            }

            // Trimite mutarea diferentiat
            curOut.println("MY_MOVE:" + row + "," + col);
            othOut.println("OPPONENT_MOVE:" + row + "," + col);

            if (game.isFinished()) {
                sendResult(game.getWinner(), p1, p2);
            } else {
                curOut.println("WAIT");
                othOut.println("YOUR_TURN");
            }
        }
    }

    // ── Ultimate 9x9 ──────────────────────────────────────────
    private void runUltimate() throws IOException {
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
            if (moveMsg == null) {
                othOut.println("OPPONENT_DISCONNECTED");
                break;
            }

            System.out.println("[Ultimate] Mesaj primit: " + moveMsg);

            // Verifica formatul corect
            if (!moveMsg.startsWith("UMOVE:")) {
                System.out.println("[Ultimate] Mesaj necunoscut ignorat: " + moveMsg);
                continue;
            }

            try {
                String[] parts = moveMsg.replace("UMOVE:", "").split(",");
                if (parts.length < 4) {
                    System.out.println("[Ultimate] Format gresit: " + moveMsg);
                    curOut.println("INVALID_MOVE");
                    curOut.println("YOUR_TURN");
                    continue;
                }

                int br = Integer.parseInt(parts[0].trim());
                int bc = Integer.parseInt(parts[1].trim());
                int sr = Integer.parseInt(parts[2].trim());
                int sc = Integer.parseInt(parts[3].trim());

                System.out.println("[Ultimate] Mutare: bigBoard(" + br + "," + bc
                        + ") smallBoard(" + sr + "," + sc + ")");

                boolean valid = game.makeMove(br, bc, sr, sc);
                if (!valid) {
                    System.out.println("[Ultimate] Mutare invalida!");
                    curOut.println("INVALID_MOVE");
                    curOut.println("YOUR_TURN");
                    continue;
                }

                // Trimite mutarea
                String moveInfo = br + "," + bc + "," + sr + "," + sc;
                curOut.println("MY_UMOVE:" + moveInfo);
                othOut.println("OPPONENT_UMOVE:" + moveInfo);

                // Urmatoarea tabla
                int nextR = game.getNextBigRow();
                int nextC = game.getNextBigCol();
                out1.println("NEXT_BOARD:" + nextR + "," + nextC);
                out2.println("NEXT_BOARD:" + nextR + "," + nextC);

                // Tabla mica castigata?
                char bigCell = game.getBigCell(br, bc);
                if (bigCell != ' ') {
                    System.out.println("[Ultimate] Tabla mare (" + br + "," + bc
                            + ") castigata de: " + bigCell);
                    out1.println("BIG_CELL:" + br + "," + bc + "," + bigCell);
                    out2.println("BIG_CELL:" + br + "," + bc + "," + bigCell);
                }

                if (game.isFinished()) {
                    char w = game.getWinner();
                    String winMsg = (w == ' ') ? "DRAW" : "WIN:" + w;
                    out1.println(winMsg);
                    out2.println(winMsg);
                    String scoreMsg = "SCORE:" + name1 + "=" + p1.getScore()
                            + ":" + name2 + "=" + p2.getScore();
                    out1.println(scoreMsg);
                    out2.println(scoreMsg);
                    System.out.println("[Ultimate] Joc terminat. Castigator: "
                            + (w == ' ' ? "Egalitate" : String.valueOf(w)));
                } else {
                    curOut.println("WAIT");
                    othOut.println("YOUR_TURN");
                }

            } catch (NumberFormatException e) {
                System.err.println("[Ultimate] Eroare parsare mutare: " + e.getMessage());
                curOut.println("INVALID_MOVE");
                curOut.println("YOUR_TURN");
            } catch (Exception e) {
                System.err.println("[Ultimate] Eroare neasteptata: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void sendResult(Player winner, Player p1, Player p2) {
        String winMsg   = (winner != null) ? "WIN:" + winner.getSymbol() : "DRAW";
        String scoreMsg = "SCORE:" + name1 + "=" + p1.getScore()
                + ":" + name2 + "=" + p2.getScore();
        out1.println(winMsg); out2.println(winMsg);
        out1.println(scoreMsg); out2.println(scoreMsg);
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