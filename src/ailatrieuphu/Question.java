/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ailatrieuphu; // Declare the package name

/**
 * Class representing a quiz question with four options and a correct answer.
 * Each question has an ID, a question text, an array of answer options (A-D),
 * and a correct answer represented by a character (A/B/C/D).
 *
 */
public class Question {

    private int id; // Unique identifier for the question
    private String questionText; // The text/content of the question
    private String[] options; // Array of 4 answer options (A, B, C, D)
    private char correctAnswer; // The correct answer (A/B/C/D)

    /**
     * Constructor to initialize all fields of a question.
     *
     * @param id the question ID
     * @param questionText the content of the question
     * @param options the array of 4 answer options
     * @param correctAnswer the correct answer as a char ('A', 'B', 'C', or 'D')
     */
    public Question(int id, String questionText, String[] options, char correctAnswer) {
        this.id = id; // Set question ID
        this.questionText = questionText; // Set question text
        this.options = options; // Set answer options
        this.correctAnswer = correctAnswer; // Set correct answer
    }

    /**
     * Get the ID of the question.
     *
     * @return the question ID
     */
    public int getId() {
        return id;
    }

    /**
     * Get the text of the question.
     *
     * @return the question text
     */
    public String getQuestionText() {
        return questionText;
    }

    /**
     * Get the array of answer options.
     *
     * @return array of 4 options (A–D)
     */
    public String[] getOptions() {
        return options;
    }

    /**
     * Get the correct answer character.
     *
     * @return the correct answer ('A', 'B', 'C', or 'D')
     */
    public char getCorrectAnswer() {
        return correctAnswer;
    }
}
