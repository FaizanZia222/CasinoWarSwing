// File: war/Deck.java
package war;

import java.util.Random;

/**
 * Deck base class:
 * - Uses Card[] array (array requirement)
 * - Implements Shufflable interface
 * - Shoe extends Deck (inheritance requirement)
 */
public class Deck implements Shufflable {

    protected Card[] cards;
    protected int topIndex;

    private final Random rng;

    public Deck(int size) {
        this.cards = new Card[size];
        this.topIndex = 0;
        this.rng = new Random();
    }

    public int remaining() {
        return cards.length - topIndex;
    }

    public Card deal() {
        if (topIndex >= cards.length) return null;
        Card c = cards[topIndex];
        topIndex++;
        return c;
    }

    @Override
    public void shuffle() {
        for (int i = cards.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
        topIndex = 0;
    }
}
