package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class GameServer {

    private static final int PORT = 5555;

    public static void main(String[] args) {
        System.out.println("=== Server TicTacToe pornit pe portul " + PORT + " ===");
        System.out.println("Se asteapta jucatori...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            // Serverul accepta perechi de jucatori la infinit
            // (poti juca mai multe runde una dupa alta)
            while (true) {
                System.out.println("\n[Server] Astept Jucatorul 1...");
                Socket socket1 = serverSocket.accept();
                System.out.println("[Server] Jucatorul 1 conectat: "
                        + socket1.getInetAddress());

                System.out.println("[Server] Astept Jucatorul 2...");
                Socket socket2 = serverSocket.accept();
                System.out.println("[Server] Jucatorul 2 conectat: "
                        + socket2.getInetAddress());

                // Porneste o sesiune de joc intr-un fir separat
                // astfel serverul poate accepta imediat o noua pereche
                GameSession session = new GameSession(socket1, socket2);
                new Thread(session).start();
                System.out.println("[Server] Sesiune noua pornita!");
            }

        } catch (IOException e) {
            System.err.println("[Server] Eroare fatala: " + e.getMessage());
        }
    }
}