/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ailatrieuphu; // Declare package name

import java.util.ArrayList; // Import ArrayList class
import java.util.Collections; // Import Collections utility class
import java.util.List; // Import List interface
import java.util.Random; // Import Random class

/**
 * This class handles all help options in the "Ai Là Triệu Phú" game.
 */
public class HelpMenu {

    private final Random random = new Random(); // Random object for generating random values

    /**
     * Help option 50:50 - removes 2 wrong answers and keeps 1 correct + 1
     * wrong.
     *
     * @param question the current question
     * @return list of 2 remaining indexes (one correct, one wrong)
     */
    public List<Integer> fiftyFifty(Question question) {
        System.out.println("📣 Quyền trợ giúp 50:50 được sử dụng..."); // Notify user 50:50 is used
        char correct = question.getCorrectAnswer(); // Get correct answer letter
        String[] options = question.getOptions(); // Get all answer options

        // Create list to store indexes of incorrect answers
        ArrayList<Integer> wrongIndexes = new ArrayList<>();
        for (int i = 0; i < 4; i++) { // Loop through all options
            if ((char) ('A' + i) != correct) { // If option is not the correct one
                wrongIndexes.add(i); // Add index to wrong answer list
            }
        }

        // Shuffle the wrong answer indexes randomly
        Collections.shuffle(wrongIndexes);
        int wrongKeep = wrongIndexes.get(0); // Keep one wrong answer randomly
        int correctIndex = correct - 'A'; // Get index of correct answer

        // Prepare the list of remaining two options
        List<Integer> remainIndexes = new ArrayList<>();
        remainIndexes.add(correctIndex); // Add correct answer index
        remainIndexes.add(wrongKeep); // Add one wrong answer index
        Collections.sort(remainIndexes); // Sort for consistent A–D display order

        // Return the remaining indexes (correct + 1 wrong)
        return remainIndexes;
    }

    /**
     * Help option to simulate calling a relative for a suggestion.
     *
     * @param question the current question
     */
    public void callingHelp(Question question) {
        System.out.println("\n📞 Đang kết nối với người thân..."); // Notify calling simulation

        try {
            Thread.sleep(5000); // Simulate waiting for 5 seconds
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Restore interrupt status
        }

        // Array of possible people to call
        String[] people = {"Bố", "Mẹ", "Người yêu", "Người yêu cũ", "Trí Tổng Tài", "Long Đại Ca"};
        String person = people[random.nextInt(people.length)]; // Randomly pick a person

        char suggestion; // Suggested answer
        if (random.nextInt(100) < 70) { // 70% chance to suggest correct answer
            suggestion = question.getCorrectAnswer();
        } else {
            do {
                suggestion = (char) ('A' + random.nextInt(4)); // Randomly pick another answer
            } while (suggestion == question.getCorrectAnswer()); // Ensure it is wrong
        }

        // Print simulated response from the "relative"
        System.out.println(person + ": “Mình nghĩ là đáp án " + suggestion + ", nhưng cũng không chắc lắm đâu!”");
    }

    /**
     * Help option to simulate audience poll results.
     *
     * @param question the current question
     */
    public void research(Question question) {
        System.out.println("\n📊 Đang khảo sát ý kiến khán giả trong trường quay..."); // Notify audience poll

        try {
            Thread.sleep(30000); // Simulate 30 seconds delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Restore interrupt status
        }

        int[] votes = new int[4]; // Array to store vote percentages for options A-D
        int correctIndex = question.getCorrectAnswer() - 'A'; // Get index of correct answer

        votes[correctIndex] = 50 + random.nextInt(21); // Assign 50–70% votes to the correct answer

        int remaining = 100 - votes[correctIndex]; // Calculate remaining votes for wrong answers
        for (int i = 0; i < 4; i++) { // Loop through all options
            if (i != correctIndex) { // Skip correct answer
                // If it's the last or no remaining votes, assign all
                int vote = (i == 3 || remaining == 0) ? remaining : random.nextInt(remaining + 1);
                votes[i] = vote; // Assign random votes to wrong option
                remaining -= vote; // Decrease remaining votes
            }
        }

        // Labels for each option
        char[] labels = {'A', 'B', 'C', 'D'};
        System.out.println("🎤 Kết quả bình chọn của khán giả:"); // Print poll header
        for (int i = 0; i < 4; i++) { // Loop and print vote percentages
            System.out.printf("%c: %d%%\n", labels[i], votes[i]);
        }
    }
}
