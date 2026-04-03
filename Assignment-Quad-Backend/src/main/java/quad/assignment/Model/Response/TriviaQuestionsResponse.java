package quad.assignment.Model.Response;

import lombok.Data;

import java.util.List;

@Data
public class TriviaQuestionsResponse {
    private String type;
    private String difficulty;
    private String category;
    private String question;
    private String correct_answer;
    private List<String> incorrect_answers;
}
