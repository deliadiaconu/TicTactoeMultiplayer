package ui;

import client.NetworkManager;
import game.GameState.GameMode;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainFrame extends JFrame implements NetworkManager.MessageListener {

    private NetworkManager network;
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private MenuPanel menuPanel;
    private BoardPanel boardPanel;           // clasic + gomoku
    private UltimateBoardPanel ultimatePanel; // ultimate
    private ScorePanel scorePanelClassic;
    private ScorePanel scorePanelUltimate;

    private char mySymbol;
    private String myName, opponentName;
    private double myScore = 0, opponentScore = 0;
    private GameMode currentMode = GameMode.CLASSIC;

    private ScorePanel activeScore() {
        return (currentMode == GameMode.ULTIMATE)
                ? scorePanelUltimate : scorePanelClassic;
    }

    public MainFrame() {
        network = new NetworkManager();
        network.setListener(this);

        setTitle("TicTacToe Multiplayer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setSize(UIConstants.WINDOW_W, UIConstants.WINDOW_H);
        setResizable(true);
        setMinimumSize(new Dimension(500, 550));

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
                menuPanel.setStatus(" Nu mă pot conecta la " + ip, Color.RED);
                menuPanel.resetButton();
                return;
            }
            // Trimite JOIN cu modul ales
            network.send("JOIN:" + name + ":" + currentMode.name());
            menuPanel.setStatus(" Conectat! Se aşteaptă adversarul...",
                    UIConstants.TEXT_DIM);
        });

        scorePanelClassic  = new ScorePanel();
        scorePanelUltimate = new ScorePanel();
        boardPanel         = new BoardPanel(3);
        ultimatePanel      = new UltimateBoardPanel();

        boardPanel.setMoveListener((row, col) -> {
            network.send("MOVE:" + row + "," + col);
            boardPanel.setMyTurn(false);
            scorePanelClassic.setStatus("Aşteaptă adversarul...", UIConstants.TEXT_DIM);
        });

        ultimatePanel.setMoveListener((br, bc, sr, sc) -> {
            network.send("UMOVE:" + br + "," + bc + "," + sr + "," + sc);
            ultimatePanel.setMyTurn(false);
            scorePanelUltimate.setStatus("Aşteaptă adversarul...", UIConstants.TEXT_DIM);
        });

        JPanel classicScreen  = buildGameScreen(boardPanel,   scorePanelClassic);
        JPanel ultimateScreen = buildGameScreen(ultimatePanel, scorePanelUltimate);

        mainPanel.add(menuPanel,      "MENU");
        mainPanel.add(classicScreen,  "GAME");
        mainPanel.add(ultimateScreen, "ULTIMATE");

        add(mainPanel);
    }

    private JPanel buildGameScreen(JComponent board, ScorePanel score) {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(UIConstants.BG_DARK);
        screen.add(score, BorderLayout.NORTH);  // fiecare ecran are propriul ScorePanel
        screen.add(board, BorderLayout.CENTER);

        JButton btn = makeNewGameButton();
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(UIConstants.BG_DARK);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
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
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(UIConstants.BG_HOVER);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(UIConstants.BG_CELL);
            }
        });

        btn.addActionListener(e -> {
            // Deconecteaza de la server
            network.disconnect();
            // Reseteaza tablele
            boardPanel.reset(3);
            ultimatePanel.reset();
            // Reseteaza scorul afisat
            myScore = 0; opponentScore = 0;
            scorePanelClassic.setStatus(" ", UIConstants.TEXT_DIM);
            scorePanelUltimate.setStatus(" ", UIConstants.TEXT_DIM);
            menuPanel.resetButton();
            menuPanel.setStatus(" ", UIConstants.TEXT_DIM);
            // Revine la meniu — jucatorul poate alege alt mod
            showMenu();
        });

        return btn;
    }

    private void showMenu()    { SwingUtilities.invokeLater(() -> cardLayout.show(mainPanel, "MENU")); }
    private void showGame() {
        SwingUtilities.invokeLater(() -> {
            cardLayout.show(mainPanel, "GAME");
            if (currentMode == GameMode.GOMOKU_15) {
                setSize(640, 700);
            } else {
                setSize(UIConstants.WINDOW_W, UIConstants.WINDOW_H);
            }
            setLocationRelativeTo(null);
        });
    }
    private void showUltimate() {
        SwingUtilities.invokeLater(() -> {
            cardLayout.show(mainPanel, "ULTIMATE");
            setSize(640, 760);
            setLocationRelativeTo(null);
        });
    }

    private void showRematchDialog() {
        // Primul dialog — rezultatul jocului
        // (WIN/DRAW deja afisat in ScorePanel, aici doar rematch)
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Vrei să joci din nou cu " + opponentName + "?",
                "Rematch?",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            network.send("REMATCH_YES");
            activeScore().setStatus(" Se aşteaptă răspunsul lui " + opponentName + "...",
                    UIConstants.TEXT_DIM);
        } else {
            network.send("REMATCH_NO");
        }
    }

    private void showWinDialog(boolean won) {
        String msg  = won ? "  Ai câștigat!" : "  Ai pierdut!";
        String titl = won ? "Victorie!" : "Înfrângere";
        JOptionPane.showMessageDialog(this, msg, titl,
                JOptionPane.INFORMATION_MESSAGE);
        // Rematch e declansat de REMATCH_REQUEST de la server — nu il apelam aici
    }

    private void showDrawDialog() {
        JOptionPane.showMessageDialog(this,
                "  Egalitate!",
                "Remiză", JOptionPane.INFORMATION_MESSAGE);
        // La fel — serverul trimite REMATCH_REQUEST dupa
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
                activeScore().setPlayerNames(xName, oName);
                activeScore().setScores(0, 0);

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
                activeScore().setTurn(mySymbol);
                activeScore().setStatus("Rândul tău!", UIConstants.COLOR_X);
            });

        } else if (message.equals("WAIT")) {
            SwingUtilities.invokeLater(() -> {
                if (currentMode == GameMode.ULTIMATE) ultimatePanel.setMyTurn(false);
                else boardPanel.setMyTurn(false);
                char op = (mySymbol == 'X') ? 'O' : 'X';
                activeScore().setTurn(op);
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
                activeScore().setStatus("⚠ Mutare invalidă!", Color.ORANGE);
            });

        } else if (message.startsWith("WIN:")) {
            char w = message.charAt(4);
            boolean iWon = (w == mySymbol);
            SwingUtilities.invokeLater(() -> {
                boardPanel.setMyTurn(false);
                ultimatePanel.setMyTurn(false);
                activeScore().setResult(
                        iWon ? "🏆  Ai câștigat!" : "  Ai pierdut!",
                        iWon ? UIConstants.COLOR_WIN : Color.RED);
                showWinDialog(iWon);  // rezultat → apoi rematch
            });

        } else if (message.equals("DRAW")) {
            SwingUtilities.invokeLater(() -> {
                boardPanel.setMyTurn(false);
                ultimatePanel.setMyTurn(false);
                activeScore().setResult("🤝  Egalitate!", UIConstants.TEXT_DIM);
                showDrawDialog();  // rezultat → apoi rematch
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
            SwingUtilities.invokeLater(() -> activeScore().setScores(xScore, oScore));


        }  else if (message.equals("REMATCH_REQUEST")) {
        SwingUtilities.invokeLater(() -> showRematchDialog());

    } else if (message.equals("REMATCH_OK")) {
        SwingUtilities.invokeLater(() -> {
            // Reseteaza tabla pentru joc nou
            if (currentMode == GameMode.ULTIMATE) {
                ultimatePanel.reset();
                showUltimate();
            } else if (currentMode == GameMode.GOMOKU_15) {
                boardPanel.reset(15);
                showGame();
            } else {
                boardPanel.reset(3);
                showGame();
            }
            activeScore().setStatus("Joc nou! Mult noroc! 🎮",
                    UIConstants.COLOR_WIN);
        });

    } else if (message.equals("REMATCH_NO")) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                    "Adversarul nu vrea să mai joace. Sesiune încheiată.",
                    "Sesiune încheiată", JOptionPane.INFORMATION_MESSAGE);
            network.disconnect();
            boardPanel.reset(3);
            ultimatePanel.reset();
            showMenu();
        });
    }else if (message.equals("OPPONENT_DISCONNECTED")) {
        SwingUtilities.invokeLater(() -> {
            activeScore().setResult("⚡ Adversarul s-a deconectat", Color.ORANGE);
            JOptionPane.showMessageDialog(this,
                    "Adversarul s-a deconectat.",
                    "Deconectat", JOptionPane.WARNING_MESSAGE);
        });
    }
    }

    @Override
    public void onDisconnected() {
        SwingUtilities.invokeLater(() ->
                activeScore().setStatus("Deconectat.", Color.RED));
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