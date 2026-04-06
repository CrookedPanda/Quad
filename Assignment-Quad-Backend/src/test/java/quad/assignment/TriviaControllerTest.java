package quad.assignment.Controllers;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import quad.assignment.Enum.Difficulty;
import quad.assignment.Enum.Encoding;
import quad.assignment.Enum.Type;
import quad.assignment.Model.AnswerModel;
import quad.assignment.Model.CategoryModel;
import quad.assignment.Model.QuestionDisplayModel;
import quad.assignment.Model.Request.TriviaRequest;
import quad.assignment.Service.TriviaService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TriviaControllerTest {

    @Test
    void getTriviaCategory_returnsCategoriesFromService() {
        // Arrange
        TriviaService triviaService = mock(TriviaService.class);
        TriviaController controller = new TriviaController(triviaService);

        CategoryModel category = new CategoryModel();
        category.setId(1);
        category.setName("General Knowledge");
        when(triviaService.getTriviaCategory()).thenReturn(List.of(category));

        // Act
        ResponseEntity<List<CategoryModel>> response = controller.getTriviaCategory();

        // Assert
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
        assertEquals("General Knowledge", response.getBody().get(0).getName());
        verify(triviaService).getTriviaCategory();
    }

    @Test
    void getTriviaDifficulty_returnsAllDifficultyValues() {
        // Arrange
        TriviaController controller = new TriviaController(mock(TriviaService.class));

        // Act
        ResponseEntity<List<String>> response = controller.getTriviaDifficulty();

        // Assert
        assertEquals(200, response.getStatusCode().value());
        assertEquals(List.of("EASY", "MEDIUM", "HARD"), response.getBody());
    }

    @Test
    void checkAnswer_returnsServiceResult() {
        // Arrange
        TriviaService triviaService = mock(TriviaService.class);
        TriviaController controller = new TriviaController(triviaService);

        AnswerModel answerModel = new AnswerModel();
        answerModel.setAnswer("Paris");
        answerModel.setGeneratedId("gen-1");
        answerModel.setQuestionId("0");

        when(triviaService.isCorrectAnswer("Paris", "gen-1", "0")).thenReturn(true);

        // Act
        ResponseEntity<Boolean> response = controller.checkAnswer(answerModel);

        // Assert
        assertEquals(200, response.getStatusCode().value());
        assertTrue(response.getBody());
        verify(triviaService).isCorrectAnswer("Paris", "gen-1", "0");
    }

    @Test
    void getTriviaQuestions_returnsQuestionsFromService() {
        // Arrange
        TriviaService triviaService = mock(TriviaService.class);
        TriviaController controller = new TriviaController(triviaService);

        TriviaRequest request = new TriviaRequest(5);
        request.setAmount(10);
        request.setCategory(9);
        request.setDifficulty(Difficulty.EASY);
        request.setEncoding(Encoding.BASE64);
        request.setType(Type.MULTIPLE);

        QuestionDisplayModel question = new QuestionDisplayModel();
        question.setQuestion("Sample question");

        when(triviaService.getTriviaQuestions(request)).thenReturn(List.of(question));

        // Act
        ResponseEntity<List<QuestionDisplayModel>> response = controller.getTriviaQuestions(request);

        // Assert
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
        assertEquals("Sample question", response.getBody().get(0).getQuestion());
        verify(triviaService).getTriviaQuestions(request);
    }
}