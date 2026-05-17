package game;

public class Board {
    // Tabla 3x3; ' ' = celula goala
    private char[][] cells;
    private static final int SIZE = 3;

    public Board() {
        cells = new char[SIZE][SIZE];
        // initializeaza toate celulele cu spatiu gol
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                cells[r][c] = ' ';
    }

    // Incearca o mutare. Returneaza true daca e valida
    public boolean makeMove(int row, int col, char symbol) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE)
            return false;  // in afara tablei
        if (cells[row][col] != ' ')
            return false;  // celula ocupata deja
        cells[row][col] = symbol;
        return true;
    }

    // Verifica daca cineva a castigat. Returneaza 'X', 'O', sau ' '
    public char checkWinner() {
        // Verificare linii
        for (int r = 0; r < SIZE; r++) {
            if (cells[r][0] != ' ' &&
                    cells[r][0] == cells[r][1] &&
                    cells[r][1] == cells[r][2])
                return cells[r][0];
        }
        // Verificare coloane
        for (int c = 0; c < SIZE; c++) {
            if (cells[0][c] != ' ' &&
                    cells[0][c] == cells[1][c] &&
                    cells[1][c] == cells[2][c])
                return cells[0][c];
        }
        // Diagonala principala
        if (cells[0][0] != ' ' &&
                cells[0][0] == cells[1][1] &&
                cells[1][1] == cells[2][2])
            return cells[0][0];
        // Diagonala secundara
        if (cells[0][2] != ' ' &&
                cells[0][2] == cells[1][1] &&
                cells[1][1] == cells[2][0])
            return cells[0][2];

        return ' ';  // nimeni nu a castigat inca
    }

    // Verifica daca tabla e plina (egalitate)
    public boolean isFull() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                if (cells[r][c] == ' ') return false;
        return true;
    }

    public char getCell(int row, int col) {
        return cells[row][col];
    }

    // Afiseaza tabla in consola (pentru testare)
    public void printBoard() {
        System.out.println("  0   1   2");
        for (int r = 0; r < SIZE; r++) {
            System.out.print(r + " ");
            for (int c = 0; c < SIZE; c++) {
                System.out.print(" " + cells[r][c] + " ");
                if (c < SIZE - 1) System.out.print("|");
            }
            System.out.println();
            if (r < SIZE - 1) System.out.println("  ----|----|----|");
        }
        System.out.println();
    }
}