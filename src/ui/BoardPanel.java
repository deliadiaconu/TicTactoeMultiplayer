package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BoardPanel extends JPanel {

    private int getOffsetX() { return (getWidth()  - getBoardPx()) / 2; }
    private int getOffsetY() { return (getHeight() - getBoardPx()) / 2; }
    private int getBoardPx() { return Math.min(getWidth(), getHeight()); }

    public interface MoveListener {
        void onMove(int row, int col);
    }

    private char[][] board;
    private int size;
    private MoveListener moveListener;
    private boolean myTurn = false;
    private int hoverRow = -1, hoverCol = -1;
    private int[] winLine = null;

    public BoardPanel(int initialSize) {
        this.size = initialSize;
        initBoard();

        setPreferredSize(new Dimension(420, 420));
        setBackground(UIConstants.BG_DARK);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (!myTurn) return;
                int boardPx  = getBoardPx();
                int cellSize = boardPx / size;
                int offsetX  = getOffsetX();
                int offsetY  = getOffsetY();

                int col = (e.getX() - offsetX) / cellSize;
                int row = (e.getY() - offsetY) / cellSize;

                if (row >= 0 && row < size && col >= 0 && col < size
                        && board[row][col] == ' ' && moveListener != null) {
                    moveListener.onMove(row, col);
                }
            }
            public void mouseMoved(MouseEvent e) {
                int boardPx  = getBoardPx();
                int cellSize = boardPx / size;
                int offsetX  = getOffsetX();
                int offsetY  = getOffsetY();

                hoverRow = (e.getY() - offsetY) / cellSize;
                hoverCol = (e.getX() - offsetX) / cellSize;
                repaint();
            }
            public void mouseExited(MouseEvent e) {
                hoverRow = -1; hoverCol = -1; repaint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int cellSize = Math.min(getWidth(), getHeight()) / size;
                hoverRow = e.getY() / cellSize;
                hoverCol = e.getX() / cellSize;
                repaint();
            }
        });
    }

    public BoardPanel() { this(3); }

    private void initBoard() {
        board = new char[size][size];
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                board[r][c] = ' ';
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int boardPx  = getBoardPx();
        int cellSize = boardPx / size;
        int offsetX  = getOffsetX();
        int offsetY  = getOffsetY();
        int pad      = (size > 3) ? 3 : UIConstants.CELL_PAD;
        float strokeW = (size > 3) ? 2f : 5f;

        // Fundal
        g2.setColor(UIConstants.BG_DARK);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Hover
        if (hoverRow >= 0 && hoverRow < size
                && hoverCol >= 0 && hoverCol < size
                && myTurn && board[hoverRow][hoverCol] == ' ') {
            g2.setColor(UIConstants.BG_HOVER);
            g2.fillRect(offsetX + hoverCol * cellSize + 1,
                    offsetY + hoverRow * cellSize + 1,
                    cellSize - 2, cellSize - 2);
        }

        // Linii grila
        g2.setColor(UIConstants.GRID_LINE);
        g2.setStroke(new BasicStroke(1f));
        for (int i = 1; i < size; i++) {
            g2.drawLine(offsetX + i * cellSize, offsetY,
                    offsetX + i * cellSize, offsetY + boardPx);
            g2.drawLine(offsetX, offsetY + i * cellSize,
                    offsetX + boardPx, offsetY + i * cellSize);
        }

        // Simboluri
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                int x = offsetX + c * cellSize + pad;
                int y = offsetY + r * cellSize + pad;
                int s = cellSize - pad * 2;
                if (s <= 0) continue;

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

        // Linie castigatoare
        if (winLine != null) {
            g2.setColor(UIConstants.COLOR_WIN);
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            int r1=winLine[0], c1=winLine[1];
            int r2=winLine[2], c2=winLine[3];
            g2.drawLine(offsetX + c1*cellSize + cellSize/2,
                    offsetY + r1*cellSize + cellSize/2,
                    offsetX + c2*cellSize + cellSize/2,
                    offsetY + r2*cellSize + cellSize/2);
        }
    }

    // ── Metode publice ─────────────────────────────────────────

    public void setCell(int row, int col, char symbol) {
        if (row >= 0 && row < size && col >= 0 && col < size) {
            board[row][col] = symbol;
            repaint();
        }
    }

    public void setMyTurn(boolean t) { this.myTurn = t; repaint(); }

    public void showWinLine(int r1, int c1, int r2, int c2) {
        this.winLine = new int[]{r1, c1, r2, c2}; repaint();
    }

    // ACEASTA e metoda critica — seteaza size INAINTE de orice altceva
    public void reset(int newSize) {
        System.out.println("[DEBUG] BoardPanel.reset() apelat cu size=" + newSize);
        this.size   = newSize;
        this.winLine = null;
        this.myTurn  = false;
        this.hoverRow = -1;
        this.hoverCol = -1;
        initBoard();  // reinitializeaza array-ul cu noul size

        // Dimensiune panou
        int px = (newSize == 15) ? 510 : 420;
        setPreferredSize(new Dimension(px, px));
        setMinimumSize(new Dimension(px, px));
        setMaximumSize(new Dimension(px, px));

        revalidate();
        repaint();
    }

    public void reset() { reset(this.size); }

    public void setMoveListener(MoveListener l) { this.moveListener = l; }
}