package ui;

import java.awt.*;

public class UIConstants {

    // ── Culori principale ──────────────────────────────────────
    public static final Color BG_DARK      = new Color(26, 26, 46);    // fundal principal
    public static final Color BG_CELL      = new Color(22, 33, 62);    // celule tabla
    public static final Color BG_HOVER     = new Color(15, 52, 96);    // hover pe celula
    public static final Color BG_PANEL     = new Color(13, 13, 30);    // panouri laterale

    public static final Color COLOR_X      = new Color(123, 97, 255);  // mov - simbolul X
    public static final Color COLOR_O      = new Color(61, 142, 255);  // albastru - simbolul O
    public static final Color COLOR_WIN    = new Color(255, 220, 80);  // galben - linia castigatoare
    public static final Color COLOR_ACTIVE = new Color(40, 60, 100);   // celula activa (Ultimate)

    public static final Color GRID_LINE    = new Color(255, 255, 255, 40);  // linii grila
    public static final Color TEXT_WHITE   = new Color(240, 240, 255);
    public static final Color TEXT_DIM     = new Color(140, 140, 180);
    public static final Color BORDER_GLOW  = new Color(123, 97, 255, 80);

    // ── Fonturi ────────────────────────────────────────────────
    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_SYMBOL   = new Font("Segoe UI", Font.BOLD, 52);
    public static final Font FONT_LABEL    = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SCORE    = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_STATUS   = new Font("Segoe UI", Font.ITALIC, 13);
    public static final Font FONT_BUTTON   = new Font("Segoe UI", Font.BOLD, 14);
    // Font mai mare pentru titlu meniu
    public static final Font FONT_TITLE_BIG = new Font("Segoe UI", Font.BOLD, 36);
    // Culoare accent pentru rematch button
    public static final Color COLOR_REMATCH = new Color(255, 160, 30);

    // ── Dimensiuni ─────────────────────────────────────────────
    public static final int WINDOW_W  = 700;
    public static final int WINDOW_H  = 600;
    public static final int BOARD_SIZE = 420;  // tabla 3x3 clasic
    public static final int CELL_PAD   = 18;   // padding interior celula
}