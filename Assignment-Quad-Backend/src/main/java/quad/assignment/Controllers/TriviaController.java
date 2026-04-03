package quad.assignment.Controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import quad.assignment.Model.AnswerModel;
import quad.assignment.Model.CategoryModel;
import quad.assignment.Enum.Difficulty;
import quad.assignment.Enum.Encoding;
import quad.assignment.Enum.Type;
import quad.assignment.Model.QuestionDisplayModel;
import quad.assignment.Model.Request.TriviaRequest;
import quad.assignment.Model.TriviaQuestionModel;
import quad.assignment.Service.TriviaService;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/trivia")
public class TriviaController {

    private final TriviaService triviaService;

    public TriviaController(TriviaService triviaService) {
        this.triviaService = triviaService;
    }

    @GetMapping("/categ")
    public ResponseEntity<List<CategoryModel>> getTriviaCategory(){
        return ResponseEntity.ok(triviaService.getTriviaCategory());
    }

    @GetMapping("/diffi")
    public ResponseEntity<List<String>> getTriviaDifficulty() {
        return ResponseEntity.ok(
                Arrays.stream(Difficulty.values())
                        .map(Enum::name)
                        .toList()
        );
    }

    @GetMapping("/type")
    public ResponseEntity<List<String>> getTriviaType() {
        return ResponseEntity.ok(
                Arrays.stream(Type.values())
                        .map(Enum::name)
                        .toList()
        );
    }

    @GetMapping("/encod")
    public ResponseEntity<List<String>> getTriviaEncoding() {
        return ResponseEntity.ok(
                Arrays.stream(Encoding.values())
                        .map(Enum::name)
                        .toList()
        );
    }

    @PostMapping("/chkAnswer")
    public ResponseEntity<Boolean> checkAnswer(@RequestBody AnswerModel answerModel){
        String answer = answerModel.getAnswer();
        String generatedId = answerModel.getGeneratedId();
        String questionId = answerModel.getQuestionId();
        Boolean isCorrect = triviaService.isCorrectAnswer(answer, generatedId, questionId);
        return ResponseEntity.ok(isCorrect);
    }

    @PostMapping
    public ResponseEntity<List<QuestionDisplayModel>> getTriviaQuestions(@RequestBody TriviaRequest request){
        final List<QuestionDisplayModel> questions = triviaService.getTriviaQuestions(request);
        return ResponseEntity.ok(questions);
    }
}
