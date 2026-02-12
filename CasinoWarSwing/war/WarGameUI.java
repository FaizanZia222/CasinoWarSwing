// File: war/WarGameUI.java
package war;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

/**
 * Swing UI for Casino War.
 * - Takes wager input
 * - Shows player/dealer cards and result text
 * - Tie choices handled via dialog
 * - Cash-out writes report file
 */
public class WarGameUI extends JFrame {

    private final WarGameEngine game;

    private final JLabel bankrollLabel;
    private final JLabel decksLabel;

    private final JLabel playerCardLabel;
    private final JLabel dealerCardLabel;

    private final JTextArea outputArea;
    private final JTextField wagerField;

    private final JComboBox<String> deckChoice;

    public WarGameUI() {
        // Game engine (logic)
        this.game = new WarGameEngine(500, 6);

        setTitle("Casino War (Swing)");
        setSize(760, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Top panel (bankroll + deck choice)
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bankrollLabel = new JLabel();
        decksLabel = new JLabel();
        top.add(bankrollLabel);
        top.add(new JLabel("   "));
        top.add(decksLabel);

        top.add(new JLabel("   Decks: "));
        deckChoice = new JComboBox<>(new String[]{"1", "6"});
        deckChoice.setSelectedItem(String.valueOf(game.getDecks()));
        top.add(deckChoice);

        JButton applyDecksBtn = new JButton("Apply Decks");
        top.add(applyDecksBtn);

        applyDecksBtn.addActionListener(e -> {
            String sel = (String) deckChoice.getSelectedItem();
            int d = Integer.parseInt(sel);
            game.setDecks(d);
            append("Changed shoe to " + d + " deck(s).");
            refreshLabels();
        });

        // Center panel (cards)
        JPanel center = new JPanel(new GridLayout(2, 2, 10, 10));
        center.setBorder(BorderFactory.createTitledBorder("Dealt Cards"));

        center.add(new JLabel("Player Card:"));
        playerCardLabel = new JLabel("(none)");
        center.add(playerCardLabel);

        center.add(new JLabel("Dealer Card:"));
        dealerCardLabel = new JLabel("(none)");
        center.add(dealerCardLabel);

        // Bottom panel (controls + output)
        JPanel bottom = new JPanel(new BorderLayout(10, 10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Wager: $"));
        wagerField = new JTextField("10", 8);
        controls.add(wagerField);

        JButton playBtn = new JButton("Play Round");
        JButton statsBtn = new JButton("Stats");
        JButton rulesBtn = new JButton("Rules");
        JButton cashOutBtn = new JButton("Cash Out (Save Report)");

        controls.add(playBtn);
        controls.add(statsBtn);
        controls.add(rulesBtn);
        controls.add(cashOutBtn);

        outputArea = new JTextArea(10, 50);
        outputArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(outputArea);

        bottom.add(controls, BorderLayout.NORTH);
        bottom.add(scroll, BorderLayout.CENTER);

        // Layout
        setLayout(new BorderLayout(10, 10));
        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // Button actions
        playBtn.addActionListener(e -> playRoundClicked());
        statsBtn.addActionListener(e -> append(game.statsText()));
        rulesBtn.addActionListener(e -> append(game.rulesText()));
        cashOutBtn.addActionListener(e -> cashOutClicked());

        refreshLabels();
        append("Welcome! Enter a wager and click Play Round.");
    }

    private void refreshLabels() {
        bankrollLabel.setText("Bankroll: $" + game.getBankroll());
        decksLabel.setText("Rounds: " + game.getRoundsPlayed() + " | Shoe: " + game.getDecks() + " deck(s)");
    }

    private void setCards(String player, String dealer) {
        playerCardLabel.setText(player);
        dealerCardLabel.setText(dealer);
    }

    private void append(String msg) {
        outputArea.append(msg + "\n");
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    private void playRoundClicked() {
        int wager;
        try {
            wager = Integer.parseInt(wagerField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Wager must be a whole number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (game.getBankroll() <= 0) {
            JOptionPane.showMessageDialog(this, "You have $0. Cash out to end.", "No Bankroll", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Run round; if tie occurs engine will request tie decision via callback
        WarGameEngine.RoundUIResult result = game.playRound(wager, this::askTieDecision);

        // Update UI
        if (result.playerCardText != null && result.dealerCardText != null) {
            setCards(result.playerCardText, result.dealerCardText);
        }
        append(result.message);

        refreshLabels();
    }

    private WarGameEngine.TieDecision askTieDecision() {
        String[] options = {"Surrender (lose half)", "Go to War (match bet)"};
        int pick = JOptionPane.showOptionDialog(
                this,
                "Tie! Choose what to do:",
                "Tie Decision",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        // If user closes dialog, default to surrender (safer)
        if (pick == 1) return WarGameEngine.TieDecision.WAR;
        return WarGameEngine.TieDecision.SURRENDER;
    }

    private void cashOutClicked() {
        String filename = "casino_war_report.txt";
        try {
            game.writeLog(filename);
            append("Cash-out saved to: " + filename);
            append("Final bankroll: $" + game.getBankroll());
            JOptionPane.showMessageDialog(this,
                    "Saved report to: " + filename + "\nFinal bankroll: $" + game.getBankroll(),
                    "Cash Out",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error writing report: " + ex.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
