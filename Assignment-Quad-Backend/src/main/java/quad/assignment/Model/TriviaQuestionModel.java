package quad.assignment.Model;

import lombok.Data;
import quad.assignment.Enum.*;

import java.util.List;

@Data
public class TriviaQuestionModel {
    private Type type;
    private Difficulty difficulty;
    private String category;
    private String question;
    private String correct_answer;
    private List<String> incorrect_answers;
}
