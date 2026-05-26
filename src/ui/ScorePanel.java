package ui;

import javax.swing.*;
import java.awt.*;

public class ScorePanel extends JPanel {

    private JLabel nameXLabel, nameOLabel;
    private JLabel scoreXLabel, scoreOLabel;
    private JLabel turnLabel;
    private JLabel statusLabel;
    private javax.swing.Timer pulseTimer;
    private float pulseAlpha = 1.0f;
    private boolean pulseDir = false;

    public ScorePanel() {
        setBackground(UIConstants.BG_PANEL);
        setPreferredSize(new Dimension(UIConstants.WINDOW_W, 90));
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0,
                new Color(255, 255, 255, 30)));
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        // ── Jucător X (stânga) ─────────────────────────────────
        JPanel leftPanel  = makePlayerCard("X", UIConstants.COLOR_X);
        // ── Centru (rând + status) ─────────────────────────────
        JPanel centerPanel = makeCenterPanel();
        // ── Jucător O (dreapta) ────────────────────────────────
        JPanel rightPanel = makePlayerCard("O", UIConstants.COLOR_O);

        add(leftPanel,   BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel,  BorderLayout.EAST);
    }

    private JPanel makePlayerCard(String symbol, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UIConstants.BG_PANEL);
        card.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));

        // Simbol X sau O
        JLabel symLabel = new JLabel(symbol);
        symLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        symLabel.setForeground(color);
        symLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Numele jucătorului
        JLabel nameLbl = new JLabel("Jucător " + symbol);
        nameLbl.setFont(UIConstants.FONT_LABEL);
        nameLbl.setForeground(UIConstants.TEXT_WHITE);
        nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Scorul
        JLabel scoreLbl = new JLabel("0.0 pct");
        scoreLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        scoreLbl.setForeground(color);
        scoreLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(symLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(nameLbl);
        card.add(Box.createVerticalStrut(2));
        card.add(scoreLbl);

        // Salvează referințele
        if (symbol.equals("X")) {
            nameXLabel  = nameLbl;
            scoreXLabel = scoreLbl;
        } else {
            nameOLabel  = nameLbl;
            scoreOLabel = scoreLbl;
        }

        return card;
    }

    private JPanel makeCenterPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(UIConstants.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        turnLabel = new JLabel("⏳ Se conectează...");
        turnLabel.setFont(UIConstants.FONT_SCORE);
        turnLabel.setForeground(UIConstants.TEXT_DIM);
        turnLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new JLabel("Aşteaptă adversarul");
        statusLabel.setFont(UIConstants.FONT_STATUS);
        statusLabel.setForeground(UIConstants.TEXT_DIM);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(Box.createVerticalGlue());
        p.add(turnLabel);
        p.add(Box.createVerticalStrut(4));
        p.add(statusLabel);
        p.add(Box.createVerticalGlue());

        return p;
    }

    // ── Metode publice ─────────────────────────────────────────

    public void setPlayerNames(String xName, String oName) {
        SwingUtilities.invokeLater(() -> {
            nameXLabel.setText(xName);
            nameOLabel.setText(oName);
        });
    }

    public void setScores(double sX, double sO) {
        SwingUtilities.invokeLater(() -> {
            // Afișează fără zecimale dacă e număr întreg
            scoreXLabel.setText(formatScore(sX) + " pct");
            scoreOLabel.setText(formatScore(sO) + " pct");
        });
    }

    private String formatScore(double s) {
        if (s == Math.floor(s)) return String.valueOf((int) s);
        return String.valueOf(s);
    }

    public void setTurn(char symbol) {
        SwingUtilities.invokeLater(() -> {
            Color baseColor = (symbol == 'X')
                    ? UIConstants.COLOR_X : UIConstants.COLOR_O;

            String name = (symbol == 'X')
                    ? nameXLabel.getText() : nameOLabel.getText();

            turnLabel.setText("▶  Rândul lui " + name);
            turnLabel.setForeground(baseColor);
            statusLabel.setText("Gândeşte-te bine...");
            statusLabel.setForeground(UIConstants.TEXT_DIM);

            // Animație pulsare
            if (pulseTimer != null) pulseTimer.stop();
            pulseAlpha = 1.0f;
            pulseDir   = false;
            pulseTimer = new javax.swing.Timer(80, e -> {
                pulseAlpha += pulseDir ? -0.05f : 0.05f;
                if (pulseAlpha >= 1.0f) { pulseAlpha = 1.0f; pulseDir = true; }
                if (pulseAlpha <= 0.4f) { pulseAlpha = 0.4f; pulseDir = false; }
                int alpha = (int)(pulseAlpha * 255);
                turnLabel.setForeground(new Color(
                        baseColor.getRed(), baseColor.getGreen(),
                        baseColor.getBlue(), alpha));
            });
            pulseTimer.start();
        });
    }

    public void setStatus(String text, Color color) {
        SwingUtilities.invokeLater(() -> {
            if (pulseTimer != null) pulseTimer.stop();
            statusLabel.setText(text);
            statusLabel.setForeground(color);
        });
    }

    public void setResult(String text, Color color) {
        SwingUtilities.invokeLater(() -> {
            if (pulseTimer != null) pulseTimer.stop();
            turnLabel.setText(text);
            turnLabel.setForeground(color);
            statusLabel.setText("Joc terminat");
            statusLabel.setForeground(UIConstants.TEXT_DIM);
        });
    }
}