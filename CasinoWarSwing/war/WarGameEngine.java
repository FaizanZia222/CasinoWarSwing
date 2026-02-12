// File: war/WarGameEngine.java
package war;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Game engine (no UI code here).
 * This keeps logic clean and helps performance/organization.
 */
public class WarGameEngine extends CardGame {

    public enum TieDecision { SURRENDER, WAR }

    /** Simple callback so the engine can ask the UI what the player wants on a tie. */
    public interface TieDecisionProvider {
        TieDecision getDecision();
    }

    public static class RoundUIResult {
        public final String playerCardText;
        public final String dealerCardText;
        public final String message;

        public RoundUIResult(String playerCardText, String dealerCardText, String message) {
            this.playerCardText = playerCardText;
            this.dealerCardText = dealerCardText;
            this.message = message;
        }
    }

    private Shoe shoe;

    // Array requirement: hands as arrays (1-card hands)
    private final Card[] playerHand;
    private final Card[] dealerHand;

    // Stats array: [wins, losses, pushes, surrenders]
    private final int[] stats;

    public WarGameEngine(int startingBankroll, int decks) {
        super(startingBankroll);
        this.shoe = new Shoe(decks);

        this.playerHand = new Card[1];
        this.dealerHand = new Card[1];

        this.stats = new int[] {0, 0, 0, 0};
    }

    public int getDecks() {
        return shoe.getDecks();
    }

    public void setDecks(int decks) {
        this.shoe = new Shoe(decks);
    }

    public int getRoundsPlayed() {
        return history.size();
    }

    public String rulesText() {
        return "RULES (Program Version)\n"
                + "1) Bet each round.\n"
                + "2) Player and dealer each draw 1 card (Ace high).\n"
                + "3) Higher card wins even money; lower card loses.\n"
                + "4) Tie: surrender (lose half) OR go to war.\n"
                + "5) War: match bet, burn 3 cards, draw again.\n"
                + "   - Win: net +bet\n"
                + "   - Lose: net -2*bet\n"
                + "   - Tie: push (net 0)\n";
    }

    public String statsText() {
        int total = stats[0] + stats[1] + stats[2] + stats[3];
        String s = "STATS\n"
                + "Wins: " + stats[0] + "\n"
                + "Losses: " + stats[1] + "\n"
                + "Pushes: " + stats[2] + "\n"
                + "Surrenders: " + stats[3] + "\n"
                + "Total rounds: " + total + "\n";

        if (total > 0) {
            double winRate = (double) stats[0] / (double) total * 100.0;
            s += String.format("Win rate: %.2f%%\n", winRate);
        }
        return s;
    }

    /**
     * Plays one round. Returns text for UI to display.
     * Uses conditional branching, operators, and arrays.
     */
    public RoundUIResult playRound(int wager, TieDecisionProvider tieProvider) {
        if (bankroll <= 0) {
            return new RoundUIResult(null, null, "You have $0. Cash out to end.");
        }

        // basic wager validation
        if (wager < 1 || wager > bankroll) {
            return new RoundUIResult(null, null, "Invalid wager. Must be between 1 and $" + bankroll + ".");
        }

        // Efficiency: reshuffle when low
        if (shoe.remaining() < 20) {
            shoe.shuffle();
        }

        round++;

        // Deal
        playerHand[0] = shoe.deal();
        dealerHand[0] = shoe.deal();

        String playerText = playerHand[0].toString();
        String dealerText = dealerHand[0].toString();

        int p = playerHand[0].value();
        int d = dealerHand[0].value();

        // Determine result
        if (p > d) {
            bankroll += wager;
            stats[0]++;
            addResult(new RoundResult(round, wager, RoundOutcome.WIN, wager));
            return new RoundUIResult(playerText, dealerText,
                    "Round " + round + ": YOU WIN!  (+$" + wager + ")");
        } else if (p < d) {
            bankroll -= wager;
            stats[1]++;
            addResult(new RoundResult(round, wager, RoundOutcome.LOSS, -wager));
            return new RoundUIResult(playerText, dealerText,
                    "Round " + round + ": YOU LOSE. (-$" + wager + ")");
        } else {
            // Tie -> ask UI what to do
            TieDecision decision = (tieProvider == null) ? TieDecision.SURRENDER : tieProvider.getDecision();
            return handleTie(wager, decision, playerText, dealerText);
        }
    }

    private RoundUIResult handleTie(int wager, TieDecision decision, String playerText, String dealerText) {
        if (decision == TieDecision.SURRENDER) {
            int loss = wager / 2; // integer division
            bankroll -= loss;
            stats[3]++;
            addResult(new RoundResult(round, wager, RoundOutcome.SURRENDER, -loss));
            return new RoundUIResult(playerText, dealerText,
                    "Round " + round + ": TIE -> You surrendered. (-$" + loss + ")");
        }

        // Must have enough bankroll to match wager
        if (bankroll < wager) {
            int loss = wager / 2;
            bankroll -= loss;
            stats[3]++;
            addResult(new RoundResult(round, wager, RoundOutcome.SURRENDER, -loss));
            return new RoundUIResult(playerText, dealerText,
                    "Round " + round + ": TIE -> Not enough money for WAR, forced surrender. (-$" + loss + ")");
        }

        int warWager = wager;

        // Burn 3 cards (for loop)
        for (int i = 0; i < 3; i++) {
            if (shoe.remaining() > 0) shoe.deal();
        }

        Card warPlayer = shoe.deal();
        Card warDealer = shoe.deal();

        int p2 = warPlayer.value();
        int d2 = warDealer.value();

        String msg = "Round " + round + ": TIE -> WAR!\n"
                + "WAR draw Player: " + warPlayer + "\n"
                + "WAR draw Dealer: " + warDealer + "\n";

        if (p2 > d2) {
            bankroll += wager; // net +wager
            stats[0]++;
            addResult(new RoundResult(round, wager, RoundOutcome.WIN, wager));
            msg += "Result: YOU WIN THE WAR! (+$" + wager + ")";
            return new RoundUIResult(playerText, dealerText, msg);
        } else if (p2 < d2) {
            bankroll -= (wager + warWager); // net -2*wager
            stats[1]++;
            addResult(new RoundResult(round, wager, RoundOutcome.LOSS, -(wager + warWager)));
            msg += "Result: YOU LOSE THE WAR. (-$" + (wager + warWager) + ")";
            return new RoundUIResult(playerText, dealerText, msg);
        } else {
            stats[2]++;
            addResult(new RoundResult(round, wager, RoundOutcome.PUSH, 0));
            msg += "Result: WAR TIE -> PUSH (no money change)";
            return new RoundUIResult(playerText, dealerText, msg);
        }
    }

    /** Interface method: writes report file */
    @Override
    public void writeLog(String filename) throws IOException {
        try (FileWriter fw = new FileWriter(filename)) {
            fw.write("CASINO WAR REPORT\n");
            fw.write("Generated: " + LocalDateTime.now() + "\n\n");

            fw.write("Final bankroll: $" + bankroll + "\n");
            fw.write("Decks used: " + getDecks() + "\n");
            fw.write("Rounds played: " + history.size() + "\n");
            fw.write("Wins: " + wins() + " | Losses: " + losses() + " | Pushes: " + pushes()
                    + " | Surrenders: " + surrenders() + "\n\n");

            fw.write("ROUND-BY-ROUND RESULTS\n");
            fw.write("----------------------\n");
            for (RoundResult r : history) {
                fw.write(r.toString() + "\n");
            }
        }
    }
}
