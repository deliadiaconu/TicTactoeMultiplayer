package game;

public class Player {
    private String name;
    private char symbol;   // 'X' sau 'O'
    private double score;

    public Player(String name, char symbol) {
        this.name = name;
        this.symbol = symbol;
        this.score = 0.0;
    }

    public void addWin()  { score += 1.0; }
    public void addDraw() { score += 0.5; }  // egalitate = 0.5 pct

    public String getName()   { return name; }
    public char getSymbol()   { return symbol; }
    public double getScore()  { return score; }

    @Override
    public String toString() {
        return name + " (" + symbol + ") - Scor: " + score;
    }
}