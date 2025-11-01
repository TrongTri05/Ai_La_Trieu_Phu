package ailatrieuphu;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class WelcomeFrame extends JFrame {

    public WelcomeFrame() {
        setTitle("Who is billionare?");
        setIconImage(new ImageIcon(getClass().getResource("/img/logo.jpg")).getImage());

        setSize(900, 900);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Panel nền
        BackgroundPanel mainPanel = new BackgroundPanel("/img/nen.jpg");
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setPreferredSize(new Dimension(1000, 800));
        setContentPane(mainPanel);

        // Tạo panel chứa nút chức năng
        JPanel buttonPanel = new JPanel(new GridLayout(5, 1, 15, 15));
        buttonPanel.setOpaque(false);
        buttonPanel.setPreferredSize(new Dimension(300, 375));

        // Tạo các nút
        JButton playButton = new JButton("Play game");
        JButton rankButton = new JButton("Ranking Board");
        JButton aboutButton = new JButton("About Us");
        JButton guideButton = new JButton("Guide");
        JButton exitButton = new JButton("Exit");

        JButton[] buttons = {playButton, rankButton, guideButton, aboutButton, exitButton};
        Font btnFont = new Font("Arial", Font.BOLD, 18);

        for (JButton btn : buttons) {
            btn.setFont(btnFont);
            btn.setFocusPainted(false);
            btn.setBackground(new Color(30, 30, 90));
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
        }

        // Hành động các nút
        playButton.addActionListener(e -> showNameInputDialog());
        rankButton.addActionListener(e -> new RankingFrame());
        aboutButton.addActionListener(e -> showAboutDialog());
        guideButton.addActionListener(e -> showGuideDialog());
        exitButton.addActionListener(e -> System.exit(0));

        // Thêm nút vào panel
        buttonPanel.add(playButton);
        buttonPanel.add(rankButton);
        buttonPanel.add(aboutButton);
        buttonPanel.add(guideButton);
        buttonPanel.add(exitButton);

        // Đưa panel xuống dưới
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 70));
        bottomPanel.add(buttonPanel);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        pack();
        setVisible(true);
    }

    // Hộp thoại nhập tên
    private void showNameInputDialog() {
        JDialog dialog = new JDialog(this, "Thông tin người chơi", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        inputPanel.setBackground(new Color(30, 30, 30));

        JLabel label = new JLabel("Nhập tên người chơi:", SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 18));

        JTextField nameField = new JTextField();
        nameField.setHorizontalAlignment(JTextField.CENTER);
        nameField.setFont(new Font("Arial", Font.PLAIN, 16));
        nameField.setBackground(new Color(50, 50, 50));
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(Color.WHITE);

        JButton confirmButton = new JButton("Bắt đầu");
        confirmButton.setFont(new Font("Arial", Font.BOLD, 16));
        confirmButton.setBackground(new Color(70, 130, 180));
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setFocusPainted(false);

        confirmButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng nhập tên!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            } else {
                dialog.dispose();
                dispose();
                new GameFrame(name);
            }
        });

        inputPanel.add(label);
        inputPanel.add(nameField);
        inputPanel.add(confirmButton);

        dialog.add(inputPanel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void showGuideDialog() {
        // Load image from resource
        URL imageUrl = getClass().getResource("/img/howToPlay.jpg");

        if (imageUrl != null) {
            // Resize the image
            ImageIcon originalIcon = new ImageIcon(imageUrl);
            Image scaledImage = originalIcon.getImage().getScaledInstance(900, 700, Image.SCALE_SMOOTH);
            ImageIcon resizedIcon = new ImageIcon(scaledImage);

            // Show image-only dialog
            JOptionPane.showMessageDialog(
                    this,
                    null, // no text message
                    "Game Guide", // title of dialog
                    JOptionPane.INFORMATION_MESSAGE,
                    resizedIcon // only the image shown
            );
        } else {
            JOptionPane.showMessageDialog(this, "Guide image not found!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAboutDialog() {
    URL imageUrl = getClass().getResource("/img/aboutus.jpg");
    if (imageUrl != null) {
        ImageIcon originalIcon = new ImageIcon(imageUrl);
        Image scaledImage = originalIcon.getImage().getScaledInstance(1300, 700, Image.SCALE_SMOOTH);
        ImageIcon resizedIcon = new ImageIcon(scaledImage);

        JOptionPane.showMessageDialog(
            this,
            null,
            "About Us",
            JOptionPane.INFORMATION_MESSAGE,
            resizedIcon
        );
    } else {
        JOptionPane.showMessageDialog(this, "Không tìm thấy ảnh About Us!", "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}




    // Panel nền
    static class BackgroundPanel extends JPanel {

        private Image backgroundImage;

        public BackgroundPanel(String imagePath) {
            try {
                URL imageURL = getClass().getResource(imagePath);
                if (imageURL != null) {
                    backgroundImage = new ImageIcon(imageURL).getImage();
                    System.out.println("Tải ảnh thành công: " + imageURL);
                } else {
                    System.err.println("Không tìm thấy ảnh: " + imagePath);
                }
            } catch (Exception e) {
                System.err.println("Lỗi khi tải ảnh nền: " + e.getMessage());
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    // Chạy chương trình
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WelcomeFrame());
        

    }
}
