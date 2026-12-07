// One player name's Wins, Losses, and Draws (in that order, D11).
// GameManager builds these fresh from the completed games each time Totals are shown.
public class PlayerTotals {
    private String name;
    private int wins;
    private int losses;
    private int draws;

    public PlayerTotals(String name) {
        this.name = name;
        this.wins = 0;
        this.losses = 0;
        this.draws = 0;
    }

    public void addWin() {
        wins++;
    }

    public void addLoss() {
        losses++;
    }

    public void addDraw() {
        draws++;
    }

    public String getName() {
        return name;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public int getDraws() {
        return draws;
    }

    public String toString() {
        return name + "   W " + wins + " / L " + losses + " / D " + draws;
    }
}
