/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ailatrieuphu; // Declare the package name

import java.io.BufferedReader; // Import BufferedReader for reading files
import java.io.FileReader; // Import FileReader for file input
import java.io.IOException; // Import IOException for handling file errors
import java.util.ArrayList; // Import ArrayList class
import java.util.HashMap; // Import HashMap class
import java.util.List; // Import List interface
import java.util.Map; // Import Map interface

/**
 * This class handles loading questions and answers from external files. Author:
 * HuynhPhiLong_CE190280-11-07-2025
 */
public class QuestionLoader {

    /**
     * Load questions and their corresponding answers from text files.
     *
     * @param questionFile path to the question data file
     * @param answerFile path to the answer key file
     * @return list of Question objects
     */
    public static List<Question> loadQuestions(String questionFile, String answerFile) {
        List<Question> questionList = new ArrayList<>(); // Store all loaded questions
        Map<Integer, Character> answerMap = new HashMap<>(); // Map of question ID to correct answer

        // Read answer file and store answers into the map
        try (BufferedReader answerReader = new BufferedReader(new FileReader(answerFile))) {
            String line; // Each line contains ID/answer
            while ((line = answerReader.readLine()) != null) {
                String[] parts = line.split("/"); // Split line into parts by "/"
                int id = Integer.parseInt(parts[0]); // Parse ID
                char answer = parts[1].trim().toUpperCase().charAt(0); // Get uppercase answer character
                answerMap.put(id, answer); // Store answer in map
            }
        } catch (IOException e) {
            // Handle error if reading answer file fails
            System.err.println("Error reading answer file: " + e.getMessage());
        }

        // Read question file and build Question objects
        try (BufferedReader questionReader = new BufferedReader(new FileReader(questionFile))) {
            String line; // Each line contains ID/text/optionA/optionB/optionC/optionD
            while ((line = questionReader.readLine()) != null) {
                String[] parts = line.split("/"); // Split line into 6 parts
                if (parts.length != 6) {
                    continue; // Skip invalid lines
                }
                int id = Integer.parseInt(parts[0]); // Parse question ID
                String questionText = parts[1]; // Extract question text
                String[] options = {parts[2], parts[3], parts[4], parts[5]}; // Store 4 options
                char correctAnswer = answerMap.getOrDefault(id, ' '); // Get correct answer from map

                // Create new Question object and add to list
                questionList.add(new Question(id, questionText, options, correctAnswer));
            }
        } catch (IOException e) {
            // Handle error if reading question file fails
            System.err.println("Error reading question file: " + e.getMessage());
        }

        // Return the full list of questions
        return questionList;
    }
}
