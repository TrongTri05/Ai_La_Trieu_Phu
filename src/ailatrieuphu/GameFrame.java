package ailatrieuphu;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Collections;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList; // Added for 50:50 help
import java.util.Random;
import ailatrieuphu.EndFrame;

public class GameFrame extends JFrame {

    private JLabel questionLabel;
    private JButton[] answerButtons = new JButton[4];
    private JLabel timerLabel;
    private Timer countdownTimer;
    private int timeLeft = 30;

    private ProgressPanel progressPanel;

    private List<Question> questions;
    // Đã bỏ GameEngine gameEngine; vì nó sẽ gây chặn UI
    private int currentQuestionIndex = 0;
    private int trueAnswerCount = 0; // Biến mới để theo dõi số Question trả lời đúng

    private JButton fiftyFiftyButton;
    private JButton callFriendButton;
    private JButton audienceHelpButton;

    private boolean usedFiftyFifty = false;
    private boolean usedCall = false;
    private boolean usedAudience = false;
    private String playerName;

    public GameFrame(String playerName) {
        this.playerName = playerName;
        setTitle("Who is billionare?");
        setIconImage(new ImageIcon(getClass().getResource("/img/logo.jpg")).getImage());

        setSize(1200, 900); // hoặc 1280 x 900 nếu bạn muốn chuẩn 16:9

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Không cần khởi tạo GameEngine với Scanner nữa vì UI sẽ xử lý input
        // gameEngine = new GameEngine(new java.util.Scanner(System.in));
        // Load all questions
        List<Question> allLoadedQuestions = QuestionLoader.loadQuestions("Question.txt", "Answer.txt");
        if (allLoadedQuestions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không thể tải Question hỏi. Trò chơi không thể bắt đầu.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Sử dụng logic mới để lấy 15 Question hỏi ngẫu nhiên từ các cấp độ
        questions = getRandom15Questions(allLoadedQuestions);

        BackgroundPanel mainPanel = new BackgroundPanel("/img/nenxanh.jpg");
        mainPanel.setLayout(null);
        setContentPane(mainPanel);

        timerLabel = new JLabel("00:30", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 36));
        timerLabel.setForeground(Color.YELLOW);
        timerLabel.setBounds(420, 30, 160, 80);

        JButton stopButton = new JButton("DỪNG CHƠI");
        stopButton.setBounds(950, 50, 140, 60);
        stopButton.setBackground(Color.RED);
        stopButton.setForeground(Color.WHITE);
        stopButton.setFont(new Font("Arial", Font.BOLD, 16));
        stopButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn dừng chơi?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                stopTimer();
                SwingUtilities.invokeLater(() -> {
                    dispose();
                    new WelcomeFrame();
                });
                SwingUtilities.invokeLater(() -> {
                    dispose(); // đóng frame hiện tại
                    new WelcomeFrame(); // mở frame mới
                });
            }
        });
        mainPanel.add(stopButton);

        JPanel questionPanel = new JPanel();
        questionPanel.setLayout(new BoxLayout(questionPanel, BoxLayout.Y_AXIS));
        questionPanel.setBounds(100, 220, 800, 100);
        questionPanel.setBackground(new Color(0, 0, 0, 160));
        questionPanel.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));

// Tạo label cho Question hỏi
        questionLabel = new JLabel("", SwingConstants.CENTER);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 26));
        questionLabel.setForeground(Color.WHITE);
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

// Tạo label cho đồng hồ
        timerLabel = new JLabel("00:30", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 28));
        timerLabel.setForeground(Color.YELLOW);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

// Thêm lần lượt vào panel
        questionPanel.add(timerLabel);
        questionPanel.add(questionLabel);
        mainPanel.add(questionPanel);

        // Help buttons
        fiftyFiftyButton = createHelpButton("/img/50.jpg", e -> useFiftyFifty());
        callFriendButton = createHelpButton("/img/call.jpg", e -> useCallFriend());
        audienceHelpButton = createHelpButton("/img/tuvan.jpg", e -> useAudienceHelp());

        fiftyFiftyButton.addActionListener(e -> useFiftyFifty());
        callFriendButton.addActionListener(e -> useCallFriend());
        audienceHelpButton.addActionListener(e -> useAudienceHelp());

        fiftyFiftyButton.setBounds(200, 350, 64, 84);
        callFriendButton.setBounds(350, 350, 64, 84);
        audienceHelpButton.setBounds(500, 350, 64, 84);

        mainPanel.add(fiftyFiftyButton);
        mainPanel.add(callFriendButton);
        mainPanel.add(audienceHelpButton);

        JLabel spaceHelp = new JLabel(new ImageIcon(getClass().getResource("/img/kg.jpg")));
        spaceHelp.setBounds(650, 350, 64, 84);
        mainPanel.add(spaceHelp);

        JPanel answerPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        answerPanel.setOpaque(false);
        answerPanel.setBounds(150, 470, 700, 250);

        char[] optionLabels = {'A', 'B', 'C', 'D'};
        for (int i = 0; i < 4; i++) {
            JButton btn = new JButton();
            btn.setFont(new Font("Arial", Font.BOLD, 18));
            btn.setBackground(new Color(0, 51, 102));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false); // Remove focus border

            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent evt) {
                    if (btn.isEnabled()) {
                        btn.setBackground(new Color(0, 102, 204));
                    }
                }

                public void mouseExited(MouseEvent evt) {
                    if (btn.isEnabled()) {
                        btn.setBackground(new Color(0, 51, 102));
                    }
                }
            });

            int index = i;
            btn.addActionListener(e -> handleAnswer(optionLabels[index], btn));

            answerButtons[i] = btn;
            answerPanel.add(btn);
        }

        mainPanel.add(answerPanel);
        setVisible(true);

        progressPanel = new ProgressPanel();
        progressPanel.setBounds(950, 150, 200, 500); // Điều chỉnh vị trí cho vừa khít
        mainPanel.add(progressPanel);

        loadQuestion();
    }

    private JButton createHelpButton(String imagePath, ActionListener action) {
        JButton button = new JButton();
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(imagePath));
            Image img = icon.getImage().getScaledInstance(64, 84, Image.SCALE_SMOOTH); // Scale to fit
            button.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            System.err.println("Không thể tải ảnh trợ giúp: " + imagePath);
            button.setText("Help"); // Fallback text
        }
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.addActionListener(action);
        return button;
    }

    private void loadQuestion() {
        if (currentQuestionIndex < questions.size() && trueAnswerCount < 15) {
            Question currentQuestion = questions.get(currentQuestionIndex);
            questionLabel.setText("<html><div style='text-align: center;'>Question " + (trueAnswerCount + 1) + ": " + currentQuestion.getQuestionText() + "</div></html>");

            progressPanel.highlightLevel(trueAnswerCount + 1);
            progressPanel.revalidate();
            progressPanel.repaint();

            String[] options = currentQuestion.getOptions();
            char[] optionLabels = {'A', 'B', 'C', 'D'};
            for (int i = 0; i < 4; i++) {
                answerButtons[i].setText(optionLabels[i] + ". " + options[i]);
                answerButtons[i].setEnabled(true);
                answerButtons[i].setBackground(new Color(0, 51, 102));
            }

            // 🔁 Thêm phần này để đảm bảo cập nhật UI không bị "đè" hoặc lỗi giao diện
            questionLabel.revalidate();
            questionLabel.repaint();
            for (JButton btn : answerButtons) {
                btn.revalidate();
                btn.repaint();
            }
            getContentPane().revalidate();
            getContentPane().repaint();
            timeLeft = 30;
            startTimer();
        } else {
            stopTimer();
            displayGameOver(trueAnswerCount);
        }
    }

    private void handleAnswer(char selectedAnswer, JButton selectedButton) {
        stopTimer();
        Question currentQuestion = questions.get(currentQuestionIndex);
        boolean isCorrect = (selectedAnswer == currentQuestion.getCorrectAnswer());

        highlightAnswer(isCorrect, selectedButton);

        // Delay to show highlight before moving to next question or game over
        Timer delayTimer = new Timer(1500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isCorrect) {
                    trueAnswerCount++;
                    currentQuestionIndex++;
//                    if (currentQuestionIndex < questions.size()) {
//                         // ✔ chỉ reset nếu còn câu hỏi
//                    }

                    if (trueAnswerCount == 15) {
                        // Tạo frame riêng cho win
                        int rewardAmount = 150_000_000;
                        int id = RankingManager.getNextId();
                        PlayerResult result = new PlayerResult(id, playerName, trueAnswerCount, rewardAmount);
                        RankingManager.saveResult(result);

                        JFrame winFrame = new JFrame("Chiến thắng!");
                        winFrame.setSize(960 , 540);
                        winFrame.setLocationRelativeTo(GameFrame.this);
                        winFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

                        JPanel panel = new JPanel();
                        panel.setLayout(new BorderLayout());
                        panel.setBackground(Color.WHITE);

// Hình ảnh chiến thắng
                        JLabel imgLabel = new JLabel(new ImageIcon(getClass().getResource("/img/Win.png")));
                        imgLabel.setHorizontalAlignment(JLabel.CENTER);

// Thông báo chiến thắng
                        JLabel message = new JLabel("🏆 Chúc mừng! Bạn đã chiến thắng 150.000.000 VND!", SwingConstants.CENTER);
                        message.setFont(new Font("Arial", Font.BOLD, 20));
                        message.setForeground(new Color(0, 128, 0));

// Thêm vào panel
                        panel.add(imgLabel, BorderLayout.CENTER);
                        panel.add(message, BorderLayout.SOUTH);

                        winFrame.add(panel);
                        winFrame.setVisible(true);

                        Timer winDelayTimer = new Timer(5000, evt -> {
                            winFrame.dispose();   // đóng frame win
                            dispose();            // đóng GameFrame hiện tại
                            new WelcomeFrame();   // mở lại màn hình chào
                        });
                        winDelayTimer.setRepeats(false); // ✅ CHẶN LẶP LẠI
                        winDelayTimer.start();

                    } else {
                        resetFiftyFiftyDisplay();
                        loadQuestion();
                    }
                } else {
                    // Trả lời sai, Game Over
                    displayGameOver(trueAnswerCount); // Truyền số Question trả lời đúng hiện tại
                    SwingUtilities.invokeLater(() -> {
                        dispose(); // đóng frame hiện tại
                        new WelcomeFrame(); // mở frame mới
                    });
                }
                ((Timer) e.getSource()).stop(); // Stop the delay timer
            }
        });
        delayTimer.setRepeats(false);
        delayTimer.start();
    }

    private void highlightAnswer(boolean isCorrect, JButton selectedButton) {
        for (JButton btn : answerButtons) {
            btn.setEnabled(false);
        }
        selectedButton.setBackground(isCorrect ? Color.GREEN : Color.RED);
        // Optionally, highlight the correct answer if the user was wrong
        if (!isCorrect) {
            Question currentQuestion = questions.get(currentQuestionIndex);
            char correctAnswerChar = currentQuestion.getCorrectAnswer();
            for (int i = 0; i < 4; i++) {
                if (('A' + i) == correctAnswerChar) {
                    answerButtons[i].setBackground(Color.GREEN);
                    break;
                }
            }
        }
    }

    private void startTimer() {
        if (countdownTimer != null && countdownTimer.isRunning()) {
            countdownTimer.stop();
        }
        timeLeft = 30;
        timerLabel.setText(String.format("00:%02d", timeLeft));

        countdownTimer = new Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText(String.format("00:%02d", timeLeft));

            // ✅ ÉP vẽ lại đúng cách
            timerLabel.revalidate();
            timerLabel.repaint();
            getContentPane().repaint();  // hoặc questionPanel.repaint() nếu bạn giữ tham chiếu

            if (timeLeft <= 0) {
                stopTimer();
                for (JButton btn : answerButtons) {
                    btn.setEnabled(false);
                }
                JOptionPane.showMessageDialog(this, "Hết giờ! Bạn đã mất lượt.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                displayGameOver(trueAnswerCount);
                SwingUtilities.invokeLater(() -> {
                    dispose();
                    new WelcomeFrame();
                });
            }
        });
        countdownTimer.start();
    }

    private int calculateReward(int correctAnswers) {
        if (correctAnswers < 5) {
            return 0;
        } else if (correctAnswers < 10) {
            return 2_000_000;
        } else if (correctAnswers < 15) {
            return 22_000_000;
        } else {
            return 150_000_000;
        }
    }

    private void stopTimer() {
        if (countdownTimer != null && countdownTimer.isRunning()) {
            countdownTimer.stop();
        }
    }

    // Phương thức displayGameOver đã được điều chỉnh để nhận số Question trả lời đúng
    private void displayGameOver(int finalTrueAnswerCount) {
        int rewardAmount = 0;
        String message;

        if (finalTrueAnswerCount < 5) {
            rewardAmount = 0;
            message = "Bạn không nhận được tiền thưởng.";
        } else if (finalTrueAnswerCount < 10) {
            rewardAmount = 2_000_000; // Checkpoint 5 reward
            message = "Chúc mừng! Bạn đã đạt mốc Question 5 và nhận được " + rewardAmount + " VND!";
        } else if (finalTrueAnswerCount < 15) {
            rewardAmount = 22_000_000; // Checkpoint 10 reward
            message = "Chúc mừng! Bạn đã đạt mốc Question 10 và nhận được " + rewardAmount + " VND!";
        } else { // Should ideally be handled by the win condition, but for completeness
            rewardAmount = 150_000_000;
            message = "🏆 Chúc mừng! Bạn đã chiến thắng với 150.000.000 VND!";
        }
        int id = RankingManager.getNextId();
        PlayerResult result = new PlayerResult(
                id,
                playerName,
                finalTrueAnswerCount,
                rewardAmount
        );

        RankingManager.saveResult(result);
        new EndFrame(rewardAmount);
//        JOptionPane.showMessageDialog(this, "Game Over!\nBạn đã trả lời đúng " + finalTrueAnswerCount + " Question.\n" + message, "Kết thúc trò chơi", JOptionPane.INFORMATION_MESSAGE);
    }

    // Help functionalities
    private void useFiftyFifty() {
        if (usedFiftyFifty) {
            JOptionPane.showMessageDialog(this, "Bạn đã dùng quyền 50:50 rồi.", "Trợ giúp 50:50", JOptionPane.WARNING_MESSAGE);
            return;
        }
        usedFiftyFifty = true;
        fiftyFiftyButton.setEnabled(false); // Disable button after use
        fiftyFiftyButton.setIcon(new ImageIcon(getClass().getResource("/img/50_used.jpg"))); // Change icon to used state

        Question currentQuestion = questions.get(currentQuestionIndex);
        char correctAnswer = currentQuestion.getCorrectAnswer();
        List<Integer> fiftyFiftyIndexes = new ArrayList<>();
        fiftyFiftyIndexes.add(correctAnswer - 'A'); // Add correct answer index

        // Find one random incorrect answer
        List<Integer> incorrectIndexes = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (('A' + i) != correctAnswer) {
                incorrectIndexes.add(i);
            }
        }
        Collections.shuffle(incorrectIndexes);
        fiftyFiftyIndexes.add(incorrectIndexes.get(0)); // Add one random incorrect answer

        // Sort to maintain A, B, C, D order for display
        Collections.sort(fiftyFiftyIndexes);

        for (int i = 0; i < 4; i++) {
            if (!fiftyFiftyIndexes.contains(i)) {
                answerButtons[i].setText(""); // Clear text
                answerButtons[i].setEnabled(false); // Disable button
                answerButtons[i].setBackground(new Color(50, 50, 50, 100)); // Grey out
            }
        }

    }

    private void resetFiftyFiftyDisplay() {
        // Re-enable all buttons and reset their text for the next question,
        // but keep the fiftyFiftyButton disabled if already used.
        Question currentQuestion = questions.get(currentQuestionIndex);
        String[] options = currentQuestion.getOptions();
        char[] optionLabels = {'A', 'B', 'C', 'D'};
        for (int i = 0; i < 4; i++) {
            answerButtons[i].setText(optionLabels[i] + ". " + options[i]);
            answerButtons[i].setEnabled(true);
            answerButtons[i].setBackground(new Color(0, 51, 102));
        }
    }

    private void useCallFriend() {
        if (usedCall) {
            JOptionPane.showMessageDialog(this, "Bạn đã gọi điện rồi.", "Trợ giúp Gọi điện", JOptionPane.WARNING_MESSAGE);
            return;
        }
        usedCall = true;
        callFriendButton.setEnabled(false);
        callFriendButton.setIcon(new ImageIcon(getClass().getResource("/img/call_used.jpg")));

        Question currentQuestion = questions.get(currentQuestionIndex);
        char friendAnswer = currentQuestion.getCorrectAnswer(); // Friend always knows the correct answer
        JOptionPane.showMessageDialog(this, "Người thân của bạn nghĩ rằng đáp án đúng là: " + friendAnswer, "Trợ giúp: Gọi điện cho người thân", JOptionPane.INFORMATION_MESSAGE);

    }

    private void useAudienceHelp() {
        if (usedAudience) {
            JOptionPane.showMessageDialog(this, "Bạn đã hỏi ý kiến khán giả rồi.", "Trợ giúp Khán giả", JOptionPane.WARNING_MESSAGE);
            return;
        }
        usedAudience = true;
        audienceHelpButton.setEnabled(false);
        audienceHelpButton.setIcon(new ImageIcon(getClass().getResource("/img/tuvan_used.jpg")));

        Question currentQuestion = questions.get(currentQuestionIndex);
        char correctAnswer = currentQuestion.getCorrectAnswer();

        // Simulate audience votes
        int[] votes = new int[4]; // A, B, C, D
        int totalVotes = 100;
        // Give correct answer a high percentage
        votes[correctAnswer - 'A'] = (int) (totalVotes * (0.5 + Math.random() * 0.3)); // 50-80%
        totalVotes -= votes[correctAnswer - 'A'];

        // Distribute remaining votes among incorrect answers
        List<Integer> incorrectIndexes = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (('A' + i) != correctAnswer) {
                incorrectIndexes.add(i);
            }
        }
        // Distribute remaining votes
        while (totalVotes > 0) {
            for (Integer index : incorrectIndexes) {
                if (totalVotes > 0) {
                    votes[index]++;
                    totalVotes--;
                }
            }
        }

        StringBuilder audienceResult = new StringBuilder("Ý kiến khán giả:\n");
        for (int i = 0; i < 4; i++) {
            audienceResult.append((char) ('A' + i)).append(": ").append(votes[i]).append("%\n");
        }
        JOptionPane.showMessageDialog(this, audienceResult.toString(), "Trợ giúp: Hỏi ý kiến khán giả", JOptionPane.INFORMATION_MESSAGE);

    }

    /**
     * Returns a random subset of a given list of questions.
     *
     * @param sourceList the list from which to select questions
     * @param count the number of questions to select
     * @return a new list containing the random subset
     */
    private static List<Question> getRandomSubset(List<Question> sourceList, int count) {
        List<Question> shuffledList = new ArrayList<>(sourceList);
        Collections.shuffle(shuffledList);
        return shuffledList.subList(0, Math.min(count, shuffledList.size()));
    }

    /**
     * Returns 15 randomly selected questions: 5 from each of 3 levels. Assumes
     * questions 1-20 are level 1, 21-40 are level 2, 41-60 are level 3.
     *
     * @param allQuestions full list of loaded questions
     * @return list of 15 questions
     */
    private static List<Question> getRandom15Questions(List<Question> allQuestions) {
        // Cảnh báo nếu không đủ Question hỏi để chia thành 3 cấp độ (mỗi cấp độ 20 Question)
        if (allQuestions.size() < 60) {
            System.err.println("Cảnh báo: Không đủ Question hỏi để chọn 15 Question (cần ít nhất 60 Question). "
                    + "Sẽ sử dụng các Question hỏi có sẵn và chọn ngẫu nhiên 15 Question (hoặc tất cả nếu ít hơn).");
            Collections.shuffle(allQuestions);
            return allQuestions.subList(0, Math.min(15, allQuestions.size()));
        }

        List<Question> level1 = allQuestions.subList(0, 20);  // Lấy Question hỏi 1–20 làm cấp độ 1
        List<Question> level2 = allQuestions.subList(20, 40); // Lấy Question hỏi 21–40 làm cấp độ 2
        List<Question> level3 = allQuestions.subList(40, 60); // Lấy Question hỏi 41–60 làm cấp độ 3

        List<Question> selected = new ArrayList<>(); // Danh sách chứa các Question hỏi đã chọn
        selected.addAll(getRandomSubset(level1, 5)); // Thêm 5 Question hỏi ngẫu nhiên từ cấp độ 1
        selected.addAll(getRandomSubset(level2, 5)); // Thêm 5 Question hỏi ngẫu nhiên từ cấp độ 2
        selected.addAll(getRandomSubset(level3, 5)); // Thêm 5 Question hỏi ngẫu nhiên từ cấp độ 3

        return selected; // Trả về danh sách 15 Question hỏi
    }

    static class BackgroundPanel extends JPanel {

        private Image backgroundImage;

        public BackgroundPanel(String imagePath) {
            try {
                backgroundImage = new ImageIcon(getClass().getResource(imagePath)).getImage();
            } catch (Exception e) {
                System.err.println("Không thể tải ảnh nền: " + imagePath);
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WelcomeFrame());
    }
}
