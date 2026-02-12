// File: war/CardGame.java
package war;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for card games.
 * Shows OOP design and organization.
 */
public abstract class CardGame implements GameLogger {

    protected int bankroll;
    protected int round;

    protected final List<RoundResult> history;

    public CardGame(int startingBankroll) {
        this.bankroll = startingBankroll;
        this.round = 0;
        this.history = new ArrayList<>();
    }

    public int getBankroll() {
        return bankroll;
    }

    public int getRound() {
        return round;
    }

    protected void addResult(RoundResult result) {
        history.add(result);
    }

    public int wins() {
        int w = 0;
        for (RoundResult r : history) if (r.getOutcome() == RoundOutcome.WIN) w++;
        return w;
    }

    public int losses() {
        int l = 0;
        for (RoundResult r : history) if (r.getOutcome() == RoundOutcome.LOSS) l++;
        return l;
    }

    public int pushes() {
        int p = 0;
        for (RoundResult r : history) if (r.getOutcome() == RoundOutcome.PUSH) p++;
        return p;
    }

    public int surrenders() {
        int s = 0;
        for (RoundResult r : history) if (r.getOutcome() == RoundOutcome.SURRENDER) s++;
        return s;
    }
}
