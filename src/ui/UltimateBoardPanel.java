package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class UltimateBoardPanel extends JPanel {

    public interface UltimateMoveListener {
        void onMove(int bigRow, int bigCol, int smallRow, int smallCol);
    }

    private char[][][][] smallBoards;  // [bigR][bigC][smallR][smallC]
    private char[][] bigBoard;         // tabla mare
    private int nextBigRow = -1, nextBigCol = -1;
    private boolean myTurn = false;
    private UltimateMoveListener moveListener;
    private int hoverBR=-1, hoverBC=-1, hoverSR=-1, hoverSC=-1;

    public UltimateBoardPanel() {
        smallBoards = new char[3][3][3][3];
        bigBoard    = new char[3][3];
        for (int br=0; br<3; br++)
            for (int bc=0; bc<3; bc++) {
                bigBoard[br][bc] = ' ';
                for (int sr=0; sr<3; sr++)
                    for (int sc=0; sc<3; sc++)
                        smallBoards[br][bc][sr][sc] = ' ';
            }

        Dimension d = new Dimension(540, 540);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
        setBackground(UIConstants.BG_DARK);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        setPreferredSize(new Dimension(540, 540));
        setBackground(UIConstants.BG_DARK);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (!myTurn) return;
                int[] idx = getCellAt(e.getX(), e.getY());
                if (idx == null) return;
                int br=idx[0], bc=idx[1], sr=idx[2], sc=idx[3];
                // Verifica daca tabla mica e activa
                if (nextBigRow != -1 && (br != nextBigRow || bc != nextBigCol)) return;
                if (bigBoard[br][bc] != ' ') return;
                if (smallBoards[br][bc][sr][sc] != ' ') return;
                if (moveListener != null) moveListener.onMove(br, bc, sr, sc);
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int[] idx = getCellAt(e.getX(), e.getY());
                if (idx != null) {
                    hoverBR=idx[0]; hoverBC=idx[1];
                    hoverSR=idx[2]; hoverSC=idx[3];
                } else { hoverBR=-1; }
                repaint();
            }
        });
    }

    // Calculeaza in ce celula e mouse-ul
    private int[] getCellAt(int px, int py) {
        int w = getWidth(), h = getHeight();
        int bigCell = w / 3;
        int smallCell = bigCell / 3;

        int br = py / bigCell, bc = px / bigCell;
        if (br < 0 || br >= 3 || bc < 0 || bc >= 3) return null;

        int localX = px - bc * bigCell;
        int localY = py - br * bigCell;
        int sr = localY / smallCell, sc = localX / smallCell;
        if (sr < 0 || sr >= 3 || sc < 0 || sc >= 3) return null;

        return new int[]{br, bc, sr, sc};
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int bigCell   = w / 3;
        int smallCell = bigCell / 3;
        int pad = 4;

        g2.setColor(UIConstants.BG_DARK);
        g2.fillRect(0, 0, w, h);

        for (int br = 0; br < 3; br++) {
            for (int bc = 0; bc < 3; bc++) {
                int originX = bc * bigCell;
                int originY = br * bigCell;

                // Fundal tabla mica — activa = mai deschis
                boolean isActive = (nextBigRow == -1 || (br == nextBigRow && bc == nextBigCol))
                        && bigBoard[br][bc] == ' ';
                g2.setColor(isActive ? UIConstants.BG_CELL : UIConstants.BG_PANEL);
                g2.fillRect(originX + 2, originY + 2, bigCell - 4, bigCell - 4);

                if (bigBoard[br][bc] != ' ' && bigBoard[br][bc] != 'D') {
                    // Tabla mica castigata — deseneaza simbolul mare
                    drawBigSymbol(g2, bigBoard[br][bc], originX, originY, bigCell);
                } else {
                    // Deseneaza celulele mici
                    for (int sr = 0; sr < 3; sr++) {
                        for (int sc = 0; sc < 3; sc++) {
                            int cx = originX + sc * smallCell;
                            int cy = originY + sr * smallCell;

                            // Hover
                            if (myTurn && br==hoverBR && bc==hoverBC
                                    && sr==hoverSR && sc==hoverSC
                                    && smallBoards[br][bc][sr][sc]==' ' && isActive) {
                                g2.setColor(UIConstants.BG_HOVER);
                                g2.fillRect(cx+1, cy+1, smallCell-2, smallCell-2);
                            }

                            // Simbol mic
                            char sym = smallBoards[br][bc][sr][sc];
                            if (sym != ' ') {
                                int x = cx + pad, y = cy + pad;
                                int s = smallCell - pad * 2;
                                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND,
                                        BasicStroke.JOIN_ROUND));
                                if (sym == 'X') {
                                    g2.setColor(UIConstants.COLOR_X);
                                    g2.drawLine(x, y, x+s, y+s);
                                    g2.drawLine(x+s, y, x, y+s);
                                } else {
                                    g2.setColor(UIConstants.COLOR_O);
                                    g2.drawOval(x, y, s, s);
                                }
                            }
                        }
                    }

                    // Linii grila mici
                    g2.setColor(UIConstants.GRID_LINE);
                    g2.setStroke(new BasicStroke(0.5f));
                    for (int i = 1; i < 3; i++) {
                        g2.drawLine(originX + i*smallCell, originY + 2,
                                originX + i*smallCell, originY + bigCell - 2);
                        g2.drawLine(originX + 2, originY + i*smallCell,
                                originX + bigCell - 2, originY + i*smallCell);
                    }
                }
            }
        }

        // Linii grila MARI (mai groase, mai vizibile)
        g2.setColor(new Color(255, 255, 255, 100));
        g2.setStroke(new BasicStroke(3f));
        for (int i = 1; i < 3; i++) {
            g2.drawLine(i * bigCell, 4, i * bigCell, h - 4);
            g2.drawLine(4, i * bigCell, w - 4, i * bigCell);
        }
    }

    private void drawBigSymbol(Graphics2D g2, char sym, int ox, int oy, int size) {
        int pad = 20;
        int s   = size - pad * 2;
        g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (sym == 'X') {
            g2.setColor(new Color(123, 97, 255, 180));
            g2.drawLine(ox+pad, oy+pad, ox+pad+s, oy+pad+s);
            g2.drawLine(ox+pad+s, oy+pad, ox+pad, oy+pad+s);
        } else {
            g2.setColor(new Color(61, 142, 255, 180));
            g2.drawOval(ox+pad, oy+pad, s, s);
        }
    }

    // ── Metode publice ─────────────────────────────────────────

    public void setSmallCell(int br, int bc, int sr, int sc, char sym) {
        smallBoards[br][bc][sr][sc] = sym; repaint();
    }

    public void setBigCell(int br, int bc, char sym) {
        bigBoard[br][bc] = sym; repaint();
    }

    public void setNextBoard(int br, int bc) {
        nextBigRow = br; nextBigCol = bc; repaint();
    }

    public void setMyTurn(boolean t) { myTurn = t; repaint(); }

    public void setMoveListener(UltimateMoveListener l) { moveListener = l; }

    public void reset() {
        for (int br=0; br<3; br++)
            for (int bc=0; bc<3; bc++) {
                bigBoard[br][bc] = ' ';
                for (int sr=0; sr<3; sr++)
                    for (int sc=0; sc<3; sc++)
                        smallBoards[br][bc][sr][sc] = ' ';
            }
        nextBigRow=-1; nextBigCol=-1; myTurn=false; repaint();
    }
}