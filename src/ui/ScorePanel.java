package ui;

import javax.swing.*;
import java.awt.*;

public class ScorePanel extends JPanel {

    private JLabel nameX, nameO;
    private JLabel scoreX, scoreO;
    private JLabel statusLabel;
    private JLabel turnIndicator;

    public ScorePanel() {
        setBackground(UIConstants.BG_PANEL);
        setPreferredSize(new Dimension(UIConstants.WINDOW_W, 80));
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        // ── Jucător X (stânga) ─────────────────────────────────
        JPanel leftPanel = makePlayerPanel("X", "Jucător 1", UIConstants.COLOR_X);
        // ── Status / Rând (centru) ─────────────────────────────
        JPanel centerPanel = makeCenterPanel();
        // ── Jucător O (dreapta) ────────────────────────────────
        JPanel rightPanel = makePlayerPanel("O", "Jucător 2", UIConstants.COLOR_O);

        add(leftPanel,   BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel,  BorderLayout.EAST);
    }

    private JPanel makePlayerPanel(String symbol, String defaultName, Color color) {
        JPanel p = new JPanel(new GridLayout(3, 1));
        p.setBackground(UIConstants.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        JLabel symLbl = new JLabel(symbol, SwingConstants.CENTER);
        symLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        symLbl.setForeground(color);

        JLabel nameLbl = new JLabel(defaultName, SwingConstants.CENTER);
        nameLbl.setFont(UIConstants.FONT_LABEL);
        nameLbl.setForeground(UIConstants.TEXT_WHITE);

        JLabel scoreLbl = new JLabel("0.0", SwingConstants.CENTER);
        scoreLbl.setFont(UIConstants.FONT_SCORE);
        scoreLbl.setForeground(color);

        p.add(symLbl);
        p.add(nameLbl);
        p.add(scoreLbl);

        // Salvam referintele pentru update ulterior
        if (symbol.equals("X")) { nameX = nameLbl; scoreX = scoreLbl; }
        else                    { nameO = nameLbl; scoreO = scoreLbl; }

        return p;
    }

    private JPanel makeCenterPanel() {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setBackground(UIConstants.BG_PANEL);

        turnIndicator = new JLabel("⏳ Se conectează...", SwingConstants.CENTER);
        turnIndicator.setFont(UIConstants.FONT_SCORE);
        turnIndicator.setForeground(UIConstants.TEXT_DIM);

        statusLabel = new JLabel("Aşteaptă adversarul", SwingConstants.CENTER);
        statusLabel.setFont(UIConstants.FONT_STATUS);
        statusLabel.setForeground(UIConstants.TEXT_DIM);

        p.add(turnIndicator);
        p.add(statusLabel);
        return p;
    }

    // ── Metode publice pentru update din GamePanel ─────────────

    public void setPlayerNames(String xName, String oName) {
        SwingUtilities.invokeLater(() -> {
            nameX.setText(xName);
            nameO.setText(oName);
        });
    }

    public void setScores(double sX, double sO) {
        SwingUtilities.invokeLater(() -> {
            scoreX.setText(String.valueOf(sX));
            scoreO.setText(String.valueOf(sO));
        });
    }

    public void setTurn(char symbol) {
        SwingUtilities.invokeLater(() -> {
            if (symbol == 'X') {
                turnIndicator.setText("▶  Rândul lui X");
                turnIndicator.setForeground(UIConstants.COLOR_X);
            } else {
                turnIndicator.setText("▶  Rândul lui O");
                turnIndicator.setForeground(UIConstants.COLOR_O);
            }
            statusLabel.setText("Gândeşte-te bine...");
            statusLabel.setForeground(UIConstants.TEXT_DIM);
        });
    }

    public void setStatus(String text, Color color) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(text);
            statusLabel.setForeground(color);
        });
    }

    public void setResult(String text, Color color) {
        SwingUtilities.invokeLater(() -> {
            turnIndicator.setText(text);
            turnIndicator.setForeground(color);
            statusLabel.setText("Joc terminat");
            statusLabel.setForeground(UIConstants.TEXT_DIM);
        });
    }
}