// File: war/Main.java
package war;

import javax.swing.SwingUtilities;

/**
 * Program: Casino War (Swing UI)
 * Purpose:
 *  - Simulate Casino War with wagering and tie options (surrender or war).
 *  - Display cards and outcomes each round.
 *  - Save a cash-out report to a text file at the end.
 *
 * Notes:
 *  - This is a student-friendly Swing GUI version.
 *  - Game logic is kept in WarGameEngine, UI is in WarGameUI.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WarGameUI ui = new WarGameUI();
            ui.setVisible(true);
        });
    }
}
