/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ailatrieuphu; // Declare package

import java.util.Arrays; // Import Arrays utility
import java.util.HashSet; // Import HashSet
import java.util.Scanner; // Import Scanner
import java.util.List; // Import List
import java.util.Set; // Import Set

/**
 * Class responsible for handling the gameplay logic.
 */
public class GameEngine {

    private boolean usedFiftyFifty = false; // Indicates if 50:50 help has been used
    private boolean usedCall = false; // Indicates if "Call a friend" help has been used
    private boolean usedAudience = false; // Indicates if "Ask the audience" help has been used
    private List<Integer> fiftyFiftyIndexes = null; // Stores remaining answer indexes after using 50:50

    private int trueAnswer = 0; // Number of consecutive correct answers
    private IOChecker checker; // Used for input validation

    /**
     * Constructor for GameEngine.
     *
     * @param scanner Scanner object for user input
     */
    public GameEngine(Scanner scanner) {
        this.checker = new IOChecker(scanner); // Initialize IOChecker
    }

    private HelpMenu helpMenu = new HelpMenu(); // Help menu handler

    // Array of rewards for each correct answer
    private final int[] reward = {
        200_000, 400_000, 600_000, 1_000_000, 2_000_000,
        3_000_000, 6_000_000, 10_000_000, 14_000_000, 22_000_000,
        30_000_000, 40_000_000, 60_000_000, 85_000_000, 150_000_000
    };

    /**
     * Play a single question round.
     *
     * @param question the current question to ask
     * @return true to continue, false to end game
     */
    public boolean playOneQuestion(Question question) {
        System.out.println("---------------------------------------------"); // Print separator
        System.out.println("Question " + (trueAnswer + 1) + ": " + question.getQuestionText()); // Show question number and content

        if (fiftyFiftyIndexes == null) {
            // Show all 4 options if 50:50 was not used
            for (int i = 0; i < 4; i++) {
                char optionLabel = (char) ('A' + i); // Convert index to letter A–D
                System.out.println(optionLabel + ". " + question.getOptions()[i]); // Show option
            }
        } else {
            // Show only remaining 2 options after 50:50
            for (int index : fiftyFiftyIndexes) {
                char optionLabel = (char) ('A' + index); // Convert index to letter A–D
                System.out.println(optionLabel + ". " + question.getOptions()[index]); // Show reduced option
            }
        }

        System.out.println("H: Trợ giúp | G: Dừng cuộc chơi"); // Show special commands

        // Define valid user choices
        Set<String> options = new HashSet<>(Arrays.asList("A", "B", "C", "D", "H", "G"));
        String choice = checker.readOption("Lựa chọn của bạn: ", options); // Ask for user input with validation

        switch (choice) {
            case "A":
            case "B":
            case "C":
            case "D":
                int index = choice.charAt(0) - 'A'; // Convert letter to index (A=0, B=1...)
                char userAnswer = (char) ('A' + index); // Convert back to character

                if (userAnswer == question.getCorrectAnswer()) {
                    System.out.println("✅ Chính xác!"); // Correct answer message
                    trueAnswer++; // Increase score
                    fiftyFiftyIndexes = null; // Reset 50:50 help for next question

                    // End game if all 15 questions are answered correctly
                    if (trueAnswer == 15) {
                        System.out.println("🏆 Chúc mừng! Bạn đã chiến thắng với 150.000.000 VND!");
                        return false;
                    }

                    return true; // Proceed to next question
                } else {
                    System.out.println("❌ Sai rồi! Đáp án đúng là: " + question.getCorrectAnswer()); // Wrong answer
                    gameOver(); // Show end game result
                    return false; // End game
                }

            case "G":
                System.out.println("👋 Bạn đã chọn dừng cuộc chơi."); // Player chose to stop
                gameOver(); // Show end game result
                return false;

            case "H":
                helpMenu(question); // Call help menu
                return playOneQuestion(question); // Replay same question after help

            default:
                return false; // Should not occur (input already validated)
        }
    }

    /**
     * Display the help menu and handle help selection.
     *
     * @param question current question
     */
    private void helpMenu(Question question) {
        System.out.println("\n--- TRỢ GIÚP ---");

        // Display available helps
        if (usedFiftyFifty) {
            System.out.println("❌ Bạn đã dùng quyền 50:50 rồi.");
        } else {
            System.out.println("1. 50:50");
        }

        if (usedCall) {
            System.out.println("❌ Bạn đã gọi điện rồi.");
        } else {
            System.out.println("2. Gọi điện cho người thân");
        }

        if (usedAudience) {
            System.out.println("❌ Bạn đã hỏi ý kiến khán giả rồi.");
        } else {
            System.out.println("3. Hỏi ý kiến khán giả");
        }

        // Collect available choices
        Set<String> helpChoice = new HashSet<>();
        if (!usedFiftyFifty) {
            helpChoice.add("1");
        }
        if (!usedCall) {
            helpChoice.add("2");
        }
        if (!usedAudience) {
            helpChoice.add("3");
        }

        // If no helps available
        if (helpChoice.isEmpty()) {
            System.out.println("⚠️ Bạn đã sử dụng hết tất cả các quyền trợ giúp.");
            return;
        }

        // Get user's choice
        String choice = checker.readOption("Chọn quyền trợ giúp: ", helpChoice);

        switch (choice) {
            case "1":
                fiftyFiftyIndexes = helpMenu.fiftyFifty(question); // Use 50:50
                usedFiftyFifty = true;
                break;
            case "2":
                helpMenu.callingHelp(question); // Use call help
                usedCall = true;
                break;
            case "3":
                helpMenu.research(question); // Use audience help
                usedAudience = true;
                break;
        }
    }

    /**
     * End the game and show the reached checkpoint reward.
     */
    private void gameOver() {
        int checkpoint;
        if (trueAnswer < 5) {
            checkpoint = 0;
        } else if (trueAnswer < 10) {
            checkpoint = 5;
        } else if (trueAnswer < 15) {
            checkpoint = 10;
        } else {
            checkpoint = 15;
        }

        System.out.println("🏁 Bạn đã dừng ở Question số: " + (trueAnswer + 1)); // Show last question reached
        if (checkpoint == 0) {
            System.out.println("💸 Bạn không nhận được tiền thưởng."); // No reward
        } else {
            System.out.println("💰 Mốc checkpoint đạt được: Question " + checkpoint); // Show checkpoint
            System.out.println("🎉 Số tiền bạn nhận được: " + reward[checkpoint - 1] + " VND"); // Show reward
        }
    }

    /**
     * Getter for number of correct answers.
     *
     * @return number of correct answers
     */
    public int getTrueAnswerCount() {
        return trueAnswer;
    }
}
