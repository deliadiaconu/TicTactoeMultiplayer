package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MenuPanel extends JPanel {

    // Callback — apelat cand jucatorul apasa "Conecteaza"
    public interface ConnectListener {
        void onConnect(String name, String ip, String mode);
    }

    private JTextField nameField;
    private JTextField ipField;
    private JComboBox<String> modeBox;
    private JButton connectBtn;
    private JLabel statusLabel;
    private ConnectListener listener;

    public MenuPanel(ConnectListener listener) {
        this.listener = listener;
        setBackground(UIConstants.BG_DARK);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 16, 8, 16);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;

        // ── Titlu ──────────────────────────────────────────────
        JLabel title = new JLabel("TicTacToe Multiplayer", SwingConstants.CENTER);
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.COLOR_X);
        add(title, gbc);

        JLabel subtitle = new JLabel("Conectează-te la o cameră de joc", SwingConstants.CENTER);
        subtitle.setFont(UIConstants.FONT_STATUS);
        subtitle.setForeground(UIConstants.TEXT_DIM);
        gbc.gridy = 1;
        add(subtitle, gbc);

        // ── Separator ─────────────────────────────────────────
        JSeparator sep = new JSeparator();
        sep.setForeground(UIConstants.GRID_LINE);
        sep.setBackground(UIConstants.GRID_LINE);
        gbc.gridy = 2; gbc.insets = new Insets(4, 16, 16, 16);
        add(sep, gbc);

        // ── Câmpuri ────────────────────────────────────────────
        gbc.gridwidth = 1; gbc.insets = new Insets(6, 16, 6, 8);

        // Numele jucătorului
        gbc.gridy = 3; gbc.gridx = 0; gbc.weightx = 0;
        add(makeLabel("Numele tău:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        nameField = makeTextField("Ex: Alice");
        add(nameField, gbc);

        // IP server
        gbc.gridy = 4; gbc.gridx = 0; gbc.weightx = 0;
        add(makeLabel("IP server:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        ipField = makeTextField("localhost");
        add(ipField, gbc);

        // Mod de joc
        gbc.gridy = 5; gbc.gridx = 0; gbc.weightx = 0;
        add(makeLabel("Mod de joc:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        modeBox = new JComboBox<>(new String[]{
                "Clasic 3×3",
                "Gomoku 15×15",
                "Ultimate 9×9"
        });
        styleComboBox(modeBox);
        add(modeBox, gbc);

        // ── Buton conectare ────────────────────────────────────
        gbc.gridy = 6; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 16, 8, 16);
        connectBtn = makeButton("🎮  Conectează-te la cameră", UIConstants.COLOR_X);
        connectBtn.addActionListener(e -> handleConnect());
        add(connectBtn, gbc);

        // ── Status ─────────────────────────────────────────────
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(UIConstants.FONT_STATUS);
        statusLabel.setForeground(UIConstants.TEXT_DIM);
        gbc.gridy = 7; gbc.insets = new Insets(4, 16, 8, 16);
        add(statusLabel, gbc);
    }

    private void handleConnect() {
        String name = nameField.getText().trim();
        String ip   = ipField.getText().trim();
        String mode = (String) modeBox.getSelectedItem();

        if (name.isEmpty()) {
            setStatus("⚠ Introdu un nume!", Color.ORANGE);
            return;
        }
        if (ip.isEmpty()) ip = "localhost";

        connectBtn.setEnabled(false);
        setStatus("Se conectează la " + ip + "...", UIConstants.TEXT_DIM);

        if (listener != null) listener.onConnect(name, ip, mode);
    }

    public void setStatus(String text, Color color) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(text);
            statusLabel.setForeground(color);
        });
    }

    public void resetButton() {
        SwingUtilities.invokeLater(() -> connectBtn.setEnabled(true));
    }

    // ── Helpers pentru stilizare ───────────────────────────────
    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConstants.FONT_LABEL);
        lbl.setForeground(UIConstants.TEXT_WHITE);
        return lbl;
    }

    private JTextField makeTextField(String placeholder) {
        JTextField tf = new JTextField(placeholder, 16);
        tf.setBackground(UIConstants.BG_CELL);
        tf.setForeground(UIConstants.TEXT_WHITE);
        tf.setCaretColor(UIConstants.TEXT_WHITE);
        tf.setFont(UIConstants.FONT_LABEL);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.GRID_LINE, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        // Sterge placeholder la focus
        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (tf.getText().equals(placeholder)) tf.setText("");
            }
            public void focusLost(FocusEvent e) {
                if (tf.getText().isEmpty()) tf.setText(placeholder);
            }
        });
        return tf;
    }

    private void styleComboBox(JComboBox<String> box) {
        box.setBackground(UIConstants.BG_CELL);
        box.setForeground(UIConstants.TEXT_WHITE);
        box.setFont(UIConstants.FONT_LABEL);
        box.setBorder(BorderFactory.createLineBorder(UIConstants.GRID_LINE, 1));
    }

    private JButton makeButton(String text, Color accent) {
        JButton btn = new JButton(text);
        btn.setFont(UIConstants.FONT_BUTTON);
        btn.setForeground(Color.WHITE);
        btn.setBackground(accent);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(280, 42));
        // Efect hover
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(accent.brighter());
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(accent);
            }
        });
        return btn;
    }
}