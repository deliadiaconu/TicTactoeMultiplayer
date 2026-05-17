package game;

public class GameState {

    public enum GameMode { CLASSIC, GOMOKU_15, ULTIMATE }
    public enum Status   { IN_PROGRESS, FINISHED }

    private Board board;
    private Player player1, player2, currentPlayer;
    private GameMode mode;
    private Status status;
    private Player winner;

    public GameState(Player p1, Player p2, GameMode mode) {
        this.player1 = p1;
        this.player2 = p2;
        this.mode    = mode;
        this.status  = Status.IN_PROGRESS;
        this.currentPlayer = p1;
        this.winner  = null;

        // Tabla si numar de simboluri necesare depind de mod
        switch (mode) {
            case CLASSIC    -> board = new Board(3);
            case GOMOKU_15  -> board = new Board(15);
            case ULTIMATE   -> board = new Board(3); // tabla mare e tot 3x3
        }
    }

    public boolean makeMove(int row, int col) {
        if (status != Status.IN_PROGRESS) return false;
        boolean valid = board.makeMove(row, col, currentPlayer.getSymbol());
        if (!valid) return false;

        int toWin = (mode == GameMode.GOMOKU_15) ? 5 : 3;
        char w = board.checkWinner(toWin);

        if (w != ' ') {
            winner = (w == 'X') ? player1 : player2;
            winner.addWin();
            status = Status.FINISHED;
        } else if (board.isFull()) {
            player1.addDraw();
            player2.addDraw();
            status = Status.FINISHED;
        } else {
            currentPlayer = (currentPlayer == player1) ? player2 : player1;
        }
        return true;
    }

    public boolean isFinished()      { return status == Status.FINISHED; }
    public Player getWinner()        { return winner; }
    public Player getCurrentPlayer() { return currentPlayer; }
    public Board getBoard()          { return board; }
    public Player getPlayer1()       { return player1; }
    public Player getPlayer2()       { return player2; }
    public GameMode getMode()        { return mode; }
}