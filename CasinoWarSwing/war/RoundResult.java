// File: war/RoundResult.java
package war;

/**
 * Stores a single round result for the final report.
 */
public class RoundResult {

    private final int roundNumber;
    private final int wager;
    private final RoundOutcome outcome;
    private final int netChange;

    public RoundResult(int roundNumber, int wager, RoundOutcome outcome, int netChange) {
        this.roundNumber = roundNumber;
        this.wager = wager;
        this.outcome = outcome;
        this.netChange = netChange;
    }

    public int getRoundNumber() { return roundNumber; }
    public int getWager() { return wager; }
    public RoundOutcome getOutcome() { return outcome; }
    public int getNetChange() { return netChange; }

    @Override
    public String toString() {
        String sign = (netChange >= 0) ? "+$" + netChange : "-$" + (-netChange);
        return "Round " + roundNumber + " | wager=$" + wager + " | " + outcome + " | net " + sign;
    }
}
