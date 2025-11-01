
package ailatrieuphu;

import javax.swing.*;
import java.awt.*;

public class ProgressPanel extends JPanel {
    private JLabel[] levelLabels = new JLabel[15];
    private final int[] prizeValues = {
        200_000, 400_000, 600_000, 1_000_000, 2_000_000,
        3_000_000, 6_000_000, 10_000_000, 14_000_000, 22_000_000,
        30_000_000, 40_000_000, 60_000_000, 85_000_000, 150_000_000
    };

    public ProgressPanel() {
        setLayout(new GridLayout(15, 1));
        setPreferredSize(new Dimension(200, 500));
        setBackground(Color.BLACK);

        for (int i = 14; i >= 0; i--) {
            levelLabels[i] = new JLabel("Question " + (i + 1) + " - " + prizeValues[i] + " VND", SwingConstants.CENTER);
            levelLabels[i].setOpaque(true);
            levelLabels[i].setBackground(new Color(0, 51, 102));
            levelLabels[i].setForeground(Color.WHITE);
            levelLabels[i].setFont(new Font("Arial", Font.BOLD, 14));
            add(levelLabels[i]);
        }
    }

    public void highlightLevel(int level) {
        for (int i = 0; i < 15; i++) {
            levelLabels[i].setBackground(new Color(0, 51, 102));
        }
        if (level >= 1 && level <= 15) {
            levelLabels[level - 1].setBackground(Color.ORANGE);
        }
    }
}
