package ui;

import client.NetworkManager;
import game.GameState.GameMode;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements NetworkManager.MessageListener {

    private NetworkManager network;
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private MenuPanel menuPanel;
    private BoardPanel boardPanel;           // clasic + gomoku
    private UltimateBoardPanel ultimatePanel; // ultimate
    private ScorePanel scorePanel;

    private char mySymbol;
    private String myName, opponentName;
    private double myScore = 0, opponentScore = 0;
    private GameMode currentMode = GameMode.CLASSIC;

    public MainFrame() {
        network = new NetworkManager();
        network.setListener(this);

        setTitle("TicTacToe Multiplayer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(UIConstants.WINDOW_W, UIConstants.WINDOW_H);
        setLocationRelativeTo(null);
        setResizable(false);

        buildUI();
        showMenu();
    }

    private void buildUI() {
        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);
        mainPanel.setBackground(UIConstants.BG_DARK);

        // ── Meniu ─────────────────────────────────────────────
        menuPanel = new MenuPanel((name, ip, modeStr) -> {
            myName = name;
            currentMode = parseMode(modeStr);

            boolean ok = network.connect(ip, 5555);
            if (!ok) {
                menuPanel.setStatus("❌ Nu mă pot conecta la " + ip, Color.RED);
                menuPanel.resetButton();
                return;
            }
            // Trimite JOIN cu modul ales
            network.send("JOIN:" + name + ":" + currentMode.name());
            menuPanel.setStatus("⏳ Conectat! Se aşteaptă adversarul...",
                    UIConstants.TEXT_DIM);
        });

        // ── Ecran joc clasic / Gomoku ──────────────────────────
        scorePanel   = new ScorePanel();
        boardPanel   = new BoardPanel(3);
        ultimatePanel = new UltimateBoardPanel();

        boardPanel.setMoveListener((row, col) -> {
            network.send("MOVE:" + row + "," + col);
            boardPanel.setMyTurn(false);
            scorePanel.setStatus("Aşteaptă adversarul...", UIConstants.TEXT_DIM);
        });

        ultimatePanel.setMoveListener((br, bc, sr, sc) -> {
            network.send("UMOVE:" + br + "," + bc + "," + sr + "," + sc);
            ultimatePanel.setMyTurn(false);
            scorePanel.setStatus("Aşteaptă adversarul...", UIConstants.TEXT_DIM);
        });

        // Panel joc clasic (board + score)
        JPanel classicScreen = buildGameScreen(boardPanel);
        // Panel joc ultimate
        JPanel ultimateScreen = buildGameScreen(ultimatePanel);

        mainPanel.add(menuPanel,      "MENU");
        mainPanel.add(classicScreen,  "GAME");
        mainPanel.add(ultimateScreen, "ULTIMATE");

        add(mainPanel);
    }

    private JPanel buildGameScreen(JComponent board) {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(UIConstants.BG_DARK);
        screen.add(scorePanel, BorderLayout.NORTH);

        // Pentru Ultimate, nu mai wrap-uim in GridBagLayout
        // ci il punem direct cu dimensiune fixa
        if (board instanceof UltimateBoardPanel) {
            board.setPreferredSize(new Dimension(540, 540));
            board.setMinimumSize(new Dimension(540, 540));
            screen.add(board, BorderLayout.CENTER);
        } else {
            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setBackground(UIConstants.BG_DARK);
            wrapper.add(board);
            screen.add(wrapper, BorderLayout.CENTER);
        }

        JButton btn = makeNewGameButton();
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(UIConstants.BG_DARK);
        btnPanel.add(btn);
        screen.add(btnPanel, BorderLayout.SOUTH);
        return screen;
    }

    private JButton makeNewGameButton() {
        JButton btn = new JButton("🔄  Joc nou");
        btn.setFont(UIConstants.FONT_BUTTON);
        btn.setForeground(Color.WHITE);
        btn.setBackground(UIConstants.BG_CELL);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            network.disconnect();
            boardPanel.reset();
            ultimatePanel.reset();
            myScore = 0; opponentScore = 0;
            showMenu();
        });
        return btn;
    }

    private void showMenu()    { SwingUtilities.invokeLater(() -> cardLayout.show(mainPanel, "MENU")); }
    private void showGame() {
        SwingUtilities.invokeLater(() -> {
            cardLayout.show(mainPanel, "GAME");
            // Redimensioneaza fereastra in functie de mod
            if (currentMode == GameMode.GOMOKU_15) {
                setSize(640, 680);
            } else {
                setSize(UIConstants.WINDOW_W, UIConstants.WINDOW_H);
            }
            setLocationRelativeTo(null); // recentreaza pe ecran
        });
    }
    private void showUltimate() {
        SwingUtilities.invokeLater(() -> {
            cardLayout.show(mainPanel, "ULTIMATE");
            setSize(620, 700);
            setLocationRelativeTo(null);
        });
    }
    @Override
    public void onMessageReceived(String message) {
        if (message.startsWith("GAME_START:")) {
            String[] parts = message.split(":");
            mySymbol     = parts[1].charAt(0);
            opponentName = parts[2];
            GameMode mode = parts.length > 3 ? parseMode(parts[3]) : GameMode.CLASSIC;
            currentMode  = mode;

            String xName = (mySymbol == 'X') ? myName : opponentName;
            String oName = (mySymbol == 'O') ? myName : opponentName;

            SwingUtilities.invokeLater(() -> {
                scorePanel.setPlayerNames(xName, oName);
                scorePanel.setScores(0, 0);

                if (mode == GameMode.GOMOKU_15) {
                    boardPanel.reset(15);
                    pack();
                    setLocationRelativeTo(null);
                    showGame();
                } else if (mode == GameMode.ULTIMATE) {
                    ultimatePanel.reset();
                    showUltimate();
                } else {
                    boardPanel.reset(3);
                    showGame();
                }
            });

        } else if (message.equals("YOUR_TURN")) {
            SwingUtilities.invokeLater(() -> {
                if (currentMode == GameMode.ULTIMATE) ultimatePanel.setMyTurn(true);
                else boardPanel.setMyTurn(true);
                scorePanel.setTurn(mySymbol);
                scorePanel.setStatus("Rândul tău!", UIConstants.COLOR_X);
            });

        } else if (message.equals("WAIT")) {
            SwingUtilities.invokeLater(() -> {
                if (currentMode == GameMode.ULTIMATE) ultimatePanel.setMyTurn(false);
                else boardPanel.setMyTurn(false);
                char op = (mySymbol == 'X') ? 'O' : 'X';
                scorePanel.setTurn(op);
            });

        } else if (message.startsWith("MY_MOVE:")) {
            String[] p = message.replace("MY_MOVE:", "").split(",");
            int row = Integer.parseInt(p[0]), col = Integer.parseInt(p[1]);
            SwingUtilities.invokeLater(() -> boardPanel.setCell(row, col, mySymbol));

        } else if (message.startsWith("OPPONENT_MOVE:")) {
            String[] p = message.replace("OPPONENT_MOVE:", "").split(",");
            int row = Integer.parseInt(p[0]), col = Integer.parseInt(p[1]);
            char op = (mySymbol == 'X') ? 'O' : 'X';
            SwingUtilities.invokeLater(() -> boardPanel.setCell(row, col, op));

        } else if (message.startsWith("MY_UMOVE:")) {
            String[] p = message.replace("MY_UMOVE:", "").split(",");
            int br=Integer.parseInt(p[0]), bc=Integer.parseInt(p[1]);
            int sr=Integer.parseInt(p[2]), sc=Integer.parseInt(p[3]);
            SwingUtilities.invokeLater(() -> ultimatePanel.setSmallCell(br,bc,sr,sc,mySymbol));

        } else if (message.startsWith("OPPONENT_UMOVE:")) {
            String[] p = message.replace("OPPONENT_UMOVE:", "").split(",");
            int br=Integer.parseInt(p[0]), bc=Integer.parseInt(p[1]);
            int sr=Integer.parseInt(p[2]), sc=Integer.parseInt(p[3]);
            char op = (mySymbol == 'X') ? 'O' : 'X';
            SwingUtilities.invokeLater(() -> ultimatePanel.setSmallCell(br,bc,sr,sc,op));

        } else if (message.startsWith("NEXT_BOARD:")) {
            String[] p = message.replace("NEXT_BOARD:", "").split(",");
            int br=Integer.parseInt(p[0]), bc=Integer.parseInt(p[1]);
            SwingUtilities.invokeLater(() -> ultimatePanel.setNextBoard(br, bc));

        } else if (message.startsWith("BIG_CELL:")) {
            String[] p = message.replace("BIG_CELL:", "").split(",");
            int br=Integer.parseInt(p[0]), bc=Integer.parseInt(p[1]);
            char sym=p[2].charAt(0);
            SwingUtilities.invokeLater(() -> ultimatePanel.setBigCell(br,bc,sym));

        } else if (message.equals("INVALID_MOVE")) {
            SwingUtilities.invokeLater(() -> {
                if (currentMode == GameMode.ULTIMATE) ultimatePanel.setMyTurn(true);
                else boardPanel.setMyTurn(true);
                scorePanel.setStatus("⚠ Mutare invalidă!", Color.ORANGE);
            });

        } else if (message.startsWith("WIN:")) {
            char w = message.charAt(4);
            boolean iWon = (w == mySymbol);
            SwingUtilities.invokeLater(() -> {
                scorePanel.setResult(iWon ? "🏆 Ai câştigat!" : "💀 Ai pierdut!",
                        iWon ? UIConstants.COLOR_WIN : Color.RED);
                JOptionPane.showMessageDialog(this,
                        iWon ? "🏆 Felicitări! Ai câştigat!" : "Ai pierdut. Mai mult noroc!",
                        iWon ? "Victorie!" : "Înfrângere",
                        JOptionPane.INFORMATION_MESSAGE);
            });

        } else if (message.equals("DRAW")) {
            SwingUtilities.invokeLater(() -> {
                scorePanel.setResult("🤝 Egalitate!", UIConstants.TEXT_DIM);
                JOptionPane.showMessageDialog(this,
                        "Egalitate! Ambii primiţi 0.5 puncte.",
                        "Remiză", JOptionPane.INFORMATION_MESSAGE);
            });

        } else if (message.startsWith("SCORE:")) {
            String[] parts = message.replace("SCORE:", "").split(":");
            for (String part : parts) {
                String[] kv = part.split("=");
                double val = Double.parseDouble(kv[1]);
                if (kv[0].equals(myName)) myScore = val;
                else opponentScore = val;
            }
            double xScore = (mySymbol=='X') ? myScore : opponentScore;
            double oScore = (mySymbol=='O') ? myScore : opponentScore;
            SwingUtilities.invokeLater(() -> scorePanel.setScores(xScore, oScore));

        } else if (message.equals("OPPONENT_DISCONNECTED")) {
            SwingUtilities.invokeLater(() -> {
                scorePanel.setResult("⚡ Adversarul s-a deconectat", Color.ORANGE);
                JOptionPane.showMessageDialog(this,
                        "Adversarul s-a deconectat.",
                        "Deconectat", JOptionPane.WARNING_MESSAGE);
            });
        }
    }

    @Override
    public void onDisconnected() {
        SwingUtilities.invokeLater(() ->
                scorePanel.setStatus("Deconectat.", Color.RED));
    }

    private GameMode parseMode(String s) {
        if (s == null) return GameMode.CLASSIC;
        switch (s.trim().toUpperCase()) {
            case "GOMOKU_15": return GameMode.GOMOKU_15;
            case "ULTIMATE":  return GameMode.ULTIMATE;
            default:          return GameMode.CLASSIC;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new MainFrame().setVisible(true);
        });
    }
}