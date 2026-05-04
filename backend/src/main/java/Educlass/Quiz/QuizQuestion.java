package Educlass.Quiz;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Ye class quiz ke ek question ko represent karti hai
@JsonIgnoreProperties(ignoreUnknown = true)
public class QuizQuestion {
    private String question;
    private List<String> options;
    private int correctAnswerIndex;

    // Getters and Setters
    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public int getCorrectAnswerIndex() {
        return correctAnswerIndex;
    }

    public void setCorrectAnswerIndex(int correctAnswerIndex) {
        this.correctAnswerIndex = correctAnswerIndex;
    }
}
