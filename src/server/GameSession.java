package server;

import game.GameState;
import game.GameState.GameMode;
import game.Player;

import java.io.*;
import java.net.Socket;

public class GameSession implements Runnable {

    private Socket socket1, socket2;
    private BufferedReader in1, in2;
    private PrintWriter out1, out2;
    private GameState gameState;
    private String name1, name2;

    public GameSession(Socket s1, Socket s2) {
        this.socket1 = s1;
        this.socket2 = s2;
    }

    @Override
    public void run() {
        try {
            // Configureaza streamurile de citire/scriere pentru fiecare socket
            in1  = new BufferedReader(new InputStreamReader(socket1.getInputStream()));
            out1 = new PrintWriter(socket1.getOutputStream(), true); // true = autoFlush

            in2  = new BufferedReader(new InputStreamReader(socket2.getInputStream()));
            out2 = new PrintWriter(socket2.getOutputStream(), true);

            // --- FAZA 1: Primeste numele jucatorilor ---
            // Protocolul: clientul trimite "JOIN:NumeJucator"
            String msg1 = in1.readLine();
            String msg2 = in2.readLine();
            name1 = msg1.replace("JOIN:", "").trim();
            name2 = msg2.replace("JOIN:", "").trim();
            System.out.println("[Sesiune] " + name1 + " vs " + name2);

            // --- FAZA 2: Porneste jocul ---
            Player p1 = new Player(name1, 'X');
            Player p2 = new Player(name2, 'O');
            gameState = new GameState(p1, p2, GameMode.CLASSIC);

            // Anunta fiecare jucator cu ce simbol joaca si cine e adversarul
            out1.println("GAME_START:X:" + name2);  // J1 afla ca e X si cine e adversarul
            out2.println("GAME_START:O:" + name1);  // J2 afla ca e O si cine e adversarul

            // Anunta cine are primul rand (intotdeauna X = jucatorul 1)
            out1.println("YOUR_TURN");
            out2.println("WAIT");

            // --- FAZA 3: Bucla principala de joc ---
            while (!gameState.isFinished()) {
                // Determina cine trebuie sa citeasca (cel cu randul curent)
                boolean isPlayer1Turn =
                        gameState.getCurrentPlayer().getSymbol() == 'X';

                BufferedReader currentIn  = isPlayer1Turn ? in1  : in2;
                PrintWriter    currentOut = isPlayer1Turn ? out1 : out2;
                PrintWriter    otherOut   = isPlayer1Turn ? out2 : out1;

                // Citeste mutarea de la jucatorul curent
                // Formatul asteptat: "MOVE:rand,coloana"
                String moveMsg = currentIn.readLine();
                if (moveMsg == null) {
                    // Jucatorul s-a deconectat
                    otherOut.println("OPPONENT_DISCONNECTED");
                    break;
                }

                System.out.println("[Sesiune] Mutare primita: " + moveMsg);

                // Parseaza "MOVE:1,2" → rand=1, col=2
                String[] parts = moveMsg.replace("MOVE:", "").split(",");
                int row = Integer.parseInt(parts[0].trim());
                int col = Integer.parseInt(parts[1].trim());

                boolean valid = gameState.makeMove(row, col);

                if (!valid) {
                    // Mutare invalida — cere din nou aceluiasi jucator
                    currentOut.println("INVALID_MOVE");
                    currentOut.println("YOUR_TURN");
                    continue;
                }

                // Trimite mutarea catre ambii jucatori ca sa isi actualizeze tabla
                // "OPPONENT_MOVE:rand,coloana" — celalalt jucator deseneaza simbolul
                if (isPlayer1Turn) {
                    out1.println("MY_MOVE:" + row + "," + col);      // J1 si-a facut mutarea
                    out2.println("OPPONENT_MOVE:" + row + "," + col); // J2 vede mutarea lui J1
                } else {
                    out2.println("MY_MOVE:" + row + "," + col);      // J2 si-a facut mutarea
                    out1.println("OPPONENT_MOVE:" + row + "," + col); // J1 vede mutarea lui J2
                }

                // Verifica daca jocul s-a terminat
                if (gameState.isFinished()) {
                    Player winner = gameState.getWinner();
                    if (winner != null) {
                        String winMsg = "WIN:" + winner.getSymbol();
                        out1.println(winMsg);
                        out2.println(winMsg);
                        System.out.println("[Sesiune] Castigator: " + winner.getName());
                    } else {
                        out1.println("DRAW");
                        out2.println("DRAW");
                        System.out.println("[Sesiune] Egalitate!");
                    }

                    // Trimite scorurile finale
                    String scoreMsg = "SCORE:" + name1 + "="
                            + gameState.getPlayer1().getScore()
                            + ":" + name2 + "="
                            + gameState.getPlayer2().getScore();
                    out1.println(scoreMsg);
                    out2.println(scoreMsg);

                } else {
                    // Jocul continua — schimba randul
                    currentOut.println("WAIT");
                    otherOut.println("YOUR_TURN");
                }
            }

        } catch (IOException e) {
            System.err.println("[Sesiune] Eroare conexiune: " + e.getMessage());
        } finally {
            // Inchide conexiunile la final
            try { if (socket1 != null) socket1.close(); } catch (IOException ignored) {}
            try { if (socket2 != null) socket2.close(); } catch (IOException ignored) {}
            System.out.println("[Sesiune] Sesiune inchisa.");
        }
    }
}