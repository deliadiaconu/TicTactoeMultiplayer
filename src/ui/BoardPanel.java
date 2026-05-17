package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BoardPanel extends JPanel {

    // Callback — apelat cand jucatorul face click pe o celula
    public interface MoveListener {
        void onMove(int row, int col);
    }

    private char[][] board;
    private static final int SIZE = 3;
    private MoveListener moveListener;
    private boolean myTurn = false;
    private int hoverRow = -1, hoverCol = -1;  // celula pe care stai cu mouse-ul
    private int[] winLine = null;  // retine linia castigatoare pentru animatie

    public BoardPanel() {
        board = new char[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                board[r][c] = ' ';

        setPreferredSize(new Dimension(UIConstants.BOARD_SIZE, UIConstants.BOARD_SIZE));
        setBackground(UIConstants.BG_DARK);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // ── Mouse listeners ────────────────────────────────────
        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (!myTurn) return;
                int cellSize = getWidth() / SIZE;
                int row = e.getY() / cellSize;
                int col = e.getX() / cellSize;
                if (row >= 0 && row < SIZE && col >= 0 && col < SIZE) {
                    if (board[row][col] == ' ' && moveListener != null) {
                        moveListener.onMove(row, col);
                    }
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int cellSize = getWidth() / SIZE;
                hoverRow = e.getY() / cellSize;
                hoverCol = e.getX() / cellSize;
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            public void mouseExited(MouseEvent e) {
                hoverRow = -1; hoverCol = -1;
                repaint();
            }
        });
    }

    // ── Desenarea tablei ───────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int cellSize = w / SIZE;
        int pad = UIConstants.CELL_PAD;

        // Fundal
        g2.setColor(UIConstants.BG_DARK);
        g2.fillRect(0, 0, w, h);

        // Celule (hover effect)
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (r == hoverRow && c == hoverCol
                        && myTurn && board[r][c] == ' ') {
                    g2.setColor(UIConstants.BG_HOVER);
                    g2.fillRoundRect(c * cellSize + 3, r * cellSize + 3,
                            cellSize - 6, cellSize - 6, 12, 12);
                }
            }
        }

        // Linii grila
        g2.setColor(UIConstants.GRID_LINE);
        g2.setStroke(new BasicStroke(2f));
        for (int i = 1; i < SIZE; i++) {
            g2.drawLine(i * cellSize, 10, i * cellSize, h - 10);  // verticale
            g2.drawLine(10, i * cellSize, w - 10, i * cellSize);  // orizontale
        }

        // Simboluri X si O
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                int x = c * cellSize + pad;
                int y = r * cellSize + pad;
                int s = cellSize - pad * 2;

                if (board[r][c] == 'X') {
                    g2.setColor(UIConstants.COLOR_X);
                    g2.drawLine(x, y, x + s, y + s);
                    g2.drawLine(x + s, y, x, y + s);

                } else if (board[r][c] == 'O') {
                    g2.setColor(UIConstants.COLOR_O);
                    g2.drawOval(x, y, s, s);
                }
            }
        }

        // Linia castigatoare (daca exista)
        if (winLine != null) {
            g2.setColor(UIConstants.COLOR_WIN);
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int r1 = winLine[0], c1 = winLine[1];
            int r2 = winLine[2], c2 = winLine[3];
            int x1 = c1 * cellSize + cellSize / 2;
            int y1 = r1 * cellSize + cellSize / 2;
            int x2 = c2 * cellSize + cellSize / 2;
            int y2 = r2 * cellSize + cellSize / 2;
            g2.drawLine(x1, y1, x2, y2);
        }
    }

    // ── Metode publice ─────────────────────────────────────────

    public void setCell(int row, int col, char symbol) {
        board[row][col] = symbol;
        repaint();
    }

    public void setMyTurn(boolean myTurn) {
        this.myTurn = myTurn;
        repaint();
    }

    public void showWinLine(int r1, int c1, int r2, int c2) {
        this.winLine = new int[]{r1, c1, r2, c2};
        repaint();
    }

    public void reset() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                board[r][c] = ' ';
        winLine = null;
        myTurn = false;
        repaint();
    }

    public void setMoveListener(MoveListener l) {
        this.moveListener = l;
    }
}