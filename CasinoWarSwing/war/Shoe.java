// File: war/Shoe.java
package war;

/**
 * Shoe = multiple decks combined.
 * Inheritance: Shoe extends Deck.
 */
public class Shoe extends Deck {

    private final int decks;

    public Shoe(int decks) {
        super(decks * 52);
        this.decks = decks;
        build();
        shuffle();
    }

    public int getDecks() {
        return decks;
    }

    private void build() {
        int idx = 0;
        for (int d = 0; d < decks; d++) {
            for (Suit s : Suit.values()) {
                for (Rank r : Rank.values()) {
                    cards[idx] = new Card(s, r);
                    idx++;
                }
            }
        }
        topIndex = 0;
    }
}
