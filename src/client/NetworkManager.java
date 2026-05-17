package client;

import java.io.*;
import java.net.Socket;

public class NetworkManager {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private MessageListener listener;

    // Interfata prin care trimitem mesajele primite catre UI
    // (o vom implementa in GameClient)
    public interface MessageListener {
        void onMessageReceived(String message);
        void onDisconnected();
    }

    public void setListener(MessageListener listener) {
        this.listener = listener;
    }

    // Conecteaza la server
    public boolean connect(String serverIP, int port) {
        try {
            socket = new Socket(serverIP, port);
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            System.out.println("[Client] Conectat la " + serverIP + ":" + port);

            // Porneste un fir separat care asculta mesaje de la server
            // (nu blocheaza firul principal al UI-ului)
            startListening();
            return true;

        } catch (IOException e) {
            System.err.println("[Client] Nu ma pot conecta: " + e.getMessage());
            return false;
        }
    }

    // Trimite un mesaj la server
    public void send(String message) {
        if (out != null) {
            out.println(message);
            System.out.println("[Client] Trimis: " + message);
        }
    }

    // Fir de ascultare — ruleaza in background
    private void startListening() {
        Thread listenerThread = new Thread(() -> {
            try {
                String message;
                // readLine() blocheaza pana cand primeste ceva
                while ((message = in.readLine()) != null) {
                    System.out.println("[Client] Primit: " + message);
                    if (listener != null) {
                        final String msg = message;
                        listener.onMessageReceived(msg);
                    }
                }
            } catch (IOException e) {
                System.err.println("[Client] Conexiune pierduta.");
            } finally {
                if (listener != null) listener.onDisconnected();
            }
        });
        listenerThread.setDaemon(true); // se opreste automat cand se inchide aplicatia
        listenerThread.start();
    }

    public void disconnect() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }
}