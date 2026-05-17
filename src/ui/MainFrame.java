package ui;

import client.NetworkManager;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements NetworkManager.MessageListener {

    private NetworkManager network;
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private MenuPanel menuPanel;
    private BoardPanel boardPanel;
    private ScorePanel scorePanel;

    private char mySymbol;
    private String myName, opponentName;
    private double myScore = 0, opponentScore = 0;

    public MainFrame() {
        network = new NetworkManager();
        network.setListener(this);

        setTitle("TicTacToe Multiplayer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(UIConstants.WINDOW_W, UIConstants.WINDOW_H);
        setLocationRelativeTo(null);  // centreaza pe ecran
        setResizable(false);
        getContentPane().setBackground(UIConstants.BG_DARK);

        buildUI();
        showMenu();
    }

    private void buildUI() {
        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);
        mainPanel.setBackground(UIConstants.BG_DARK);

        // ── Ecranul de meniu ───────────────────────────────────
        menuPanel = new MenuPanel((name, ip, mode) -> {
            myName = name;
            boolean ok = network.connect(ip, 5555);
            if (!ok) {
                menuPanel.setStatus(" Nu mă pot conecta la " + ip, Color.RED);
                menuPanel.resetButton();
                return;
            }
            network.send("JOIN:" + name);
            menuPanel.setStatus("⏳ Conectat! Se aşteaptă adversarul...",
                    UIConstants.TEXT_DIM);
        });

        // ── Ecranul de joc ─────────────────────────────────────
        scorePanel = new ScorePanel();
        boardPanel = new BoardPanel();
        boardPanel.setMoveListener((row, col) -> {
            network.send("MOVE:" + row + "," + col);
            boardPanel.setMyTurn(false);
            scorePanel.setStatus("Aşteaptă adversarul...", UIConstants.TEXT_DIM);
        });

        JPanel gameScreen = new JPanel(new BorderLayout(0, 0));
        gameScreen.setBackground(UIConstants.BG_DARK);
        gameScreen.add(scorePanel, BorderLayout.NORTH);

        // Tabla centrata
        JPanel boardWrapper = new JPanel(new GridBagLayout());
        boardWrapper.setBackground(UIConstants.BG_DARK);
        boardWrapper.add(boardPanel);
        gameScreen.add(boardWrapper, BorderLayout.CENTER);

        // Buton "Joc nou" jos
        JButton newGameBtn = makeNewGameButton();
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(UIConstants.BG_DARK);
        btnPanel.add(newGameBtn);
        gameScreen.add(btnPanel, BorderLayout.SOUTH);

        mainPanel.add(menuPanel, "MENU");
        mainPanel.add(gameScreen, "GAME");

        add(mainPanel);
    }

    private JButton makeNewGameButton() {
        JButton btn = new JButton("  Joc nou");
        btn.setFont(UIConstants.FONT_BUTTON);
        btn.setForeground(Color.WHITE);
        btn.setBackground(UIConstants.BG_CELL);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            // Deconecteaza si revine la meniu
            network.disconnect();
            boardPanel.reset();
            myScore = 0; opponentScore = 0;
            showMenu();
        });
        return btn;
    }

    private void showMenu() {
        SwingUtilities.invokeLater(() -> cardLayout.show(mainPanel, "MENU"));
    }

    private void showGame() {
        SwingUtilities.invokeLater(() -> cardLayout.show(mainPanel, "GAME"));
    }

    // ── Procesarea mesajelor de la server ──────────────────────
    @Override
    public void onMessageReceived(String message) {
        // ATENTIE: acest callback vine din firul de retea,
        // orice update de UI trebuie facut cu SwingUtilities.invokeLater!

        if (message.startsWith("GAME_START:")) {
            // Format: "GAME_START:X:NumeAdversar"
            String[] parts = message.split(":");
            mySymbol     = parts[1].charAt(0);
            opponentName = parts[2];

            String xName = (mySymbol == 'X') ? myName : opponentName;
            String oName = (mySymbol == 'O') ? myName : opponentName;

            SwingUtilities.invokeLater(() -> {
                scorePanel.setPlayerNames(xName, oName);
                scorePanel.setScores(0, 0);
                showGame();
            });

        } else if (message.equals("YOUR_TURN")) {
            SwingUtilities.invokeLater(() -> {
                boardPanel.setMyTurn(true);
                scorePanel.setTurn(mySymbol);
                scorePanel.setStatus("Rândul tău — fă o mutare!", UIConstants.COLOR_X);
            });

        } else if (message.equals("WAIT")) {
            SwingUtilities.invokeLater(() -> {
                boardPanel.setMyTurn(false);
                char opSym = (mySymbol == 'X') ? 'O' : 'X';
                scorePanel.setTurn(opSym);
            });

        } else if (message.startsWith("MY_MOVE:")) {
            // Deseneaza propria mutare pe tabla
            String[] parts = message.replace("MY_MOVE:", "").split(",");
            int row = Integer.parseInt(parts[0]);
            int col = Integer.parseInt(parts[1]);
            SwingUtilities.invokeLater(() -> boardPanel.setCell(row, col, mySymbol));

        } else if (message.startsWith("OPPONENT_MOVE:")) {
            // Deseneaza mutarea adversarului
            String[] parts = message.replace("OPPONENT_MOVE:", "").split(",");
            int row = Integer.parseInt(parts[0]);
            int col = Integer.parseInt(parts[1]);
            char opSym = (mySymbol == 'X') ? 'O' : 'X';
            SwingUtilities.invokeLater(() -> boardPanel.setCell(row, col, opSym));

        } else if (message.equals("INVALID_MOVE")) {
            SwingUtilities.invokeLater(() -> {
                boardPanel.setMyTurn(true);
                scorePanel.setStatus("⚠ Mutare invalidă! Încearcă altă celulă.",
                        Color.ORANGE);
            });

        } else if (message.startsWith("WIN:")) {
            char winnerSym = message.charAt(4);
            boolean iWon = (winnerSym == mySymbol);
            SwingUtilities.invokeLater(() -> {
                boardPanel.setMyTurn(false);
                if (iWon) {
                    scorePanel.setResult("  Ai câştigat!", UIConstants.COLOR_WIN);
                    showWinDialog(true);
                } else {
                    scorePanel.setResult("  Ai pierdut!", Color.RED);
                    showWinDialog(false);
                }
            });

        } else if (message.equals("DRAW")) {
            SwingUtilities.invokeLater(() -> {
                boardPanel.setMyTurn(false);
                scorePanel.setResult("  Egalitate!", UIConstants.TEXT_DIM);
                showDrawDialog();
            });

        } else if (message.startsWith("SCORE:")) {
            // Format: "SCORE:Alice=3.0:Bob=1.5"
            String[] parts = message.replace("SCORE:", "").split(":");
            for (String part : parts) {
                String[] kv = part.split("=");
                double val = Double.parseDouble(kv[1]);
                if (kv[0].equals(myName))       myScore = val;
                else                            opponentScore = val;
            }
            double xScore = (mySymbol == 'X') ? myScore : opponentScore;
            double oScore = (mySymbol == 'O') ? myScore : opponentScore;
            SwingUtilities.invokeLater(() -> scorePanel.setScores(xScore, oScore));

        } else if (message.equals("OPPONENT_DISCONNECTED")) {
            SwingUtilities.invokeLater(() -> {
                scorePanel.setResult("⚡ Adversarul s-a deconectat", Color.ORANGE);
                JOptionPane.showMessageDialog(this,
                        "Adversarul s-a deconectat. Jocul s-a încheiat.",
                        "Deconectat", JOptionPane.WARNING_MESSAGE);
            });
        }
    }

    private void showWinDialog(boolean won) {
        String msg  = won ? " Felicitări! Ai câştigat!" : "Ai pierdut. Mai mult noroc!";
        String titl = won ? "Victorie!" : "Înfrângere";
        JOptionPane.showMessageDialog(this, msg, titl, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showDrawDialog() {
        JOptionPane.showMessageDialog(this,
                "Egalitate! Ambii primiţi 0.5 puncte.",
                "Remiză", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void onDisconnected() {
        SwingUtilities.invokeLater(() ->
                scorePanel.setStatus("Deconectat de la server.", Color.RED));
    }

    // ── Punct de intrare ───────────────────────────────────────
    public static void main(String[] args) {
        // Ruleaza UI pe Event Dispatch Thread — regula de baza in Swing
        SwingUtilities.invokeLater(() -> {
            try {
                // Tema Look & Feel mai moderna
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new MainFrame().setVisible(true);
        });
    }
}