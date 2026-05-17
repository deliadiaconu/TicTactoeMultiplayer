package game;

public class Board {

    private char[][] cells;
    private int size;

    public Board(int size) {
        this.size = size;
        cells = new char[size][size];
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                cells[r][c] = ' ';
    }

    // Constructor implicit pentru 3x3 clasic (compatibilitate cu codul vechi)
    public Board() { this(3); }

    public boolean makeMove(int row, int col, char symbol) {
        if (row < 0 || row >= size || col < 0 || col >= size) return false;
        if (cells[row][col] != ' ') return false;
        cells[row][col] = symbol;
        return true;
    }

    // checkWinner pentru clasic 3x3
    public char checkWinner() {
        return checkWinner(3);
    }

    // checkWinner generic — cauta N simboluri la rand
    public char checkWinner(int toWin) {
        // Linii orizontale
        for (int r = 0; r < size; r++)
            for (int c = 0; c <= size - toWin; c++) {
                char ch = cells[r][c];
                if (ch == ' ') continue;
                boolean win = true;
                for (int k = 1; k < toWin; k++)
                    if (cells[r][c + k] != ch) { win = false; break; }
                if (win) return ch;
            }
        // Coloane verticale
        for (int r = 0; r <= size - toWin; r++)
            for (int c = 0; c < size; c++) {
                char ch = cells[r][c];
                if (ch == ' ') continue;
                boolean win = true;
                for (int k = 1; k < toWin; k++)
                    if (cells[r + k][c] != ch) { win = false; break; }
                if (win) return ch;
            }
        // Diagonala principala
        for (int r = 0; r <= size - toWin; r++)
            for (int c = 0; c <= size - toWin; c++) {
                char ch = cells[r][c];
                if (ch == ' ') continue;
                boolean win = true;
                for (int k = 1; k < toWin; k++)
                    if (cells[r + k][c + k] != ch) { win = false; break; }
                if (win) return ch;
            }
        // Diagonala secundara
        for (int r = 0; r <= size - toWin; r++)
            for (int c = toWin - 1; c < size; c++) {
                char ch = cells[r][c];
                if (ch == ' ') continue;
                boolean win = true;
                for (int k = 1; k < toWin; k++)
                    if (cells[r + k][c - k] != ch) { win = false; break; }
                if (win) return ch;
            }
        return ' ';
    }

    public boolean isFull() {
        for (int r = 0; r < size; r++)
            for (int c = 0; c < size; c++)
                if (cells[r][c] == ' ') return false;
        return true;
    }

    public char getCell(int row, int col) { return cells[row][col]; }
    public int getSize() { return size; }

    // Afiseaza tabla in consola (doar pentru testare)
    public void printBoard() {
        System.out.print("  ");
        for (int c = 0; c < size; c++) System.out.print("  " + c + " ");
        System.out.println();

        for (int r = 0; r < size; r++) {
            System.out.print(r + " ");
            for (int c = 0; c < size; c++) {
                System.out.print(" " + cells[r][c] + " ");
                if (c < size - 1) System.out.print("|");
            }
            System.out.println();
            if (r < size - 1) {
                System.out.print("  ");
                for (int c = 0; c < size; c++) {
                    System.out.print("---");
                    if (c < size - 1) System.out.print("+");
                }
                System.out.println();
            }
        }
        System.out.println();
    }

}