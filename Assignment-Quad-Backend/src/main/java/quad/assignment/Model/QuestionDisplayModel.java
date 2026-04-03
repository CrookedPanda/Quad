package quad.assignment.Model;

import lombok.Data;
import quad.assignment.Enum.*;

import java.util.List;

@Data
public class QuestionDisplayModel {
    private Type type;
    private Difficulty difficulty;
    private String category;
    private String question;
    private List<String> answers;
    private String generatedId;
}
