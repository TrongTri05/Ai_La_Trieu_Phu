package ailatrieuphu;

import javax.swing.*;
import java.awt.*;

public class EndFrame extends JDialog {
    public EndFrame(int rewardAmount) {
        setTitle("Game Over");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setModal(true); // Hiển thị đè lên như thông báo
        setUndecorated(false); // Có tiêu đề

        JPanel panel = new JPanel() {
            Image bg = new ImageIcon(getClass().getResource("/img/end_background.jpg")).getImage();
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel title = new JLabel("Game Over", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.RED);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel wonLabel = new JLabel("You Won", SwingConstants.CENTER);
        wonLabel.setFont(new Font("Arial", Font.BOLD, 22));
        wonLabel.setForeground(Color.WHITE);
        wonLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel prizeLabel = new JLabel("Prize: " + rewardAmount + " VND", SwingConstants.CENTER);
        prizeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        prizeLabel.setForeground(Color.YELLOW);
        prizeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel retryLabel = new JLabel("Do you wish to retry?", SwingConstants.CENTER);
        retryLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        retryLabel.setForeground(Color.WHITE);
        retryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        JButton retryButton = new JButton("ReTry");
        JButton exitButton = new JButton("Exit");

        retryButton.addActionListener(e -> {
            dispose();
        });

        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(retryButton);
        buttonPanel.add(exitButton);

        panel.add(Box.createVerticalStrut(30));
        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        panel.add(wonLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(prizeLabel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(retryLabel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(buttonPanel);

        add(panel);
        setVisible(true);
    }
}
