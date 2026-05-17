package game;

public class GameState {
    public enum GameMode { CLASSIC, GOMOKU_15, ULTIMATE }
    public enum Status   { WAITING, IN_PROGRESS, FINISHED }

    private Board board;
    private Player player1;   // intotdeauna X
    private Player player2;   // intotdeauna O
    private Player currentPlayer;
    private GameMode mode;
    private Status status;
    private Player winner;    // null daca egalitate sau inca in joc

    public GameState(Player p1, Player p2, GameMode mode) {
        this.player1 = p1;
        this.player2 = p2;
        this.mode = mode;
        this.board = new Board();
        this.currentPlayer = p1;  // X incepe mereu
        this.status = Status.IN_PROGRESS;
        this.winner = null;
    }

    // Incearca o mutare. Returneaza true daca e valida si o proceseaza
    public boolean makeMove(int row, int col) {
        if (status != Status.IN_PROGRESS) return false;

        boolean valid = board.makeMove(row, col, currentPlayer.getSymbol());
        if (!valid) return false;

        // Verifica daca s-a terminat jocul
        char w = board.checkWinner();
        if (w != ' ') {
            winner = (w == 'X') ? player1 : player2;
            winner.addWin();
            status = Status.FINISHED;
        } else if (board.isFull()) {
            // Egalitate - ambii primesc 0.5
            player1.addDraw();
            player2.addDraw();
            status = Status.FINISHED;
        } else {
            // Schimba randul
            currentPlayer = (currentPlayer == player1) ? player2 : player1;
        }
        return true;
    }

    public boolean isFinished()         { return status == Status.FINISHED; }
    public Player getWinner()           { return winner; } // null = egalitate
    public Player getCurrentPlayer()    { return currentPlayer; }
    public Board getBoard()             { return board; }
    public Player getPlayer1()          { return player1; }
    public Player getPlayer2()          { return player2; }
}