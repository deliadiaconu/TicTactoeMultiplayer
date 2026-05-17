package game;

public class UltimateGameState {

    // Tabla mare 3x3 — cine a castigat fiecare tabla mica
    private char[][] bigBoard;
    // Cele 9 table mici, fiecare 3x3
    private char[][][][] smallBoards;

    private Player player1, player2, currentPlayer;
    private char winner = ' ';
    private boolean finished = false;

    // Unde TREBUIE sa joace urmatorul jucator (-1 = oriunde)
    private int nextBigRow = -1, nextBigCol = -1;

    public UltimateGameState(Player p1, Player p2) {
        this.player1 = p1;
        this.player2 = p2;
        this.currentPlayer = p1;

        bigBoard    = new char[3][3];
        smallBoards = new char[3][3][3][3];

        for (int br = 0; br < 3; br++)
            for (int bc = 0; bc < 3; bc++) {
                bigBoard[br][bc] = ' ';
                for (int sr = 0; sr < 3; sr++)
                    for (int sc = 0; sc < 3; sc++)
                        smallBoards[br][bc][sr][sc] = ' ';
            }
    }

    // Returneaza true daca mutarea e valida
    public boolean makeMove(int bigR, int bigC, int smallR, int smallC) {
        if (finished) return false;

        // Verifica daca jucatorul joaca in tabla corecta
        if (nextBigRow != -1 && (bigR != nextBigRow || bigC != nextBigCol))
            return false;

        // Verifica daca tabla mare e deja castigata
        if (bigBoard[bigR][bigC] != ' ') return false;

        // Verifica daca celula mica e libera
        if (smallBoards[bigR][bigC][smallR][smallC] != ' ') return false;

        // Executa mutarea
        char sym = currentPlayer.getSymbol();
        smallBoards[bigR][bigC][smallR][smallC] = sym;

        // Verifica daca tabla mica a fost castigata
        char smallWinner = checkSmallBoard(bigR, bigC);
        if (smallWinner != ' ') {
            bigBoard[bigR][bigC] = smallWinner;
            // Verifica daca tabla MARE a fost castigata
            char bigWinner = checkBigBoard();
            if (bigWinner != ' ') {
                winner = bigWinner;
                finished = true;
                if (bigWinner == 'X') { player1.addWin(); player2.addWin(); }
                else                  { player2.addWin(); player1.addWin(); }
                return true;
            }
        } else if (isSmallBoardFull(bigR, bigC)) {
            // Tabla mica plina fara castigator = remiza locala, marcheaza cu 'D'
            bigBoard[bigR][bigC] = 'D';
        }

        // Verifica daca toata tabla mare e plina = remiza globala
        if (isBigBoardFull()) {
            finished = true;
            player1.addDraw();
            player2.addDraw();
            return true;
        }

        // Urmatorul jucator trebuie sa joace in tabla (smallR, smallC)
        // daca acea tabla nu e deja terminata
        if (bigBoard[smallR][smallC] == ' ') {
            nextBigRow = smallR;
            nextBigCol = smallC;
        } else {
            nextBigRow = -1;  // poate juca oriunde
            nextBigCol = -1;
        }

        // Schimba randul
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
        return true;
    }

    private char checkSmallBoard(int bigR, int bigC) {
        char[][] b = smallBoards[bigR][bigC];
        // Linii
        for (int r = 0; r < 3; r++)
            if (b[r][0] != ' ' && b[r][0] == b[r][1] && b[r][1] == b[r][2])
                return b[r][0];
        // Coloane
        for (int c = 0; c < 3; c++)
            if (b[0][c] != ' ' && b[0][c] == b[1][c] && b[1][c] == b[2][c])
                return b[0][c];
        // Diagonale
        if (b[0][0] != ' ' && b[0][0] == b[1][1] && b[1][1] == b[2][2]) return b[0][0];
        if (b[0][2] != ' ' && b[0][2] == b[1][1] && b[1][1] == b[2][0]) return b[0][2];
        return ' ';
    }

    private char checkBigBoard() {
        char[][] b = bigBoard;
        for (int r = 0; r < 3; r++)
            if (b[r][0] != ' ' && b[r][0] != 'D'
                    && b[r][0] == b[r][1] && b[r][1] == b[r][2])
                return b[r][0];
        for (int c = 0; c < 3; c++)
            if (b[0][c] != ' ' && b[0][c] != 'D'
                    && b[0][c] == b[1][c] && b[1][c] == b[2][c])
                return b[0][c];
        if (b[0][0] != ' ' && b[0][0] != 'D'
                && b[0][0] == b[1][1] && b[1][1] == b[2][2]) return b[0][0];
        if (b[0][2] != ' ' && b[0][2] != 'D'
                && b[0][2] == b[1][1] && b[1][1] == b[2][0]) return b[0][2];
        return ' ';
    }

    private boolean isSmallBoardFull(int bigR, int bigC) {
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                if (smallBoards[bigR][bigC][r][c] == ' ') return false;
        return true;
    }

    private boolean isBigBoardFull() {
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                if (bigBoard[r][c] == ' ') return false;
        return true;
    }

    public boolean isFinished()      { return finished; }
    public char getWinner()          { return winner; }  // ' ' = remiza
    public Player getCurrentPlayer() { return currentPlayer; }
    public char getBigCell(int r, int c)                     { return bigBoard[r][c]; }
    public char getSmallCell(int br, int bc, int sr, int sc) { return smallBoards[br][bc][sr][sc]; }
    public int getNextBigRow()       { return nextBigRow; }
    public int getNextBigCol()       { return nextBigCol; }
    public Player getPlayer1()       { return player1; }
    public Player getPlayer2()       { return player2; }
}