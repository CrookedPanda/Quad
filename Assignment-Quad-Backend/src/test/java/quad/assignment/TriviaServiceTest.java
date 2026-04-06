package quad.assignment.Service;

import org.junit.jupiter.api.Test;
import quad.assignment.Enum.Difficulty;
import quad.assignment.Enum.Type;
import quad.assignment.Model.QuestionDisplayModel;
import quad.assignment.Model.TriviaQuestionModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TriviaServiceTest {

    @Test
    void mapTriviaQuestions_mapsFieldsAndIncludesAllAnswers() {
        // Arrange
        TriviaService triviaService = new TriviaService(mock(org.springframework.web.reactive.function.client.WebClient.class), mock(RedisService.class));

        TriviaQuestionModel triviaQuestionModel = new TriviaQuestionModel();
        triviaQuestionModel.setType(Type.MULTIPLE);
        triviaQuestionModel.setDifficulty(Difficulty.MEDIUM);
        triviaQuestionModel.setCategory("Science");
        triviaQuestionModel.setQuestion("What is H2O?");
        triviaQuestionModel.setCorrect_answer("Water");
        triviaQuestionModel.setIncorrect_answers(List.of("Oxygen", "Hydrogen", "Helium"));

        // Act
        QuestionDisplayModel result = triviaService.mapTriviaQuestions(triviaQuestionModel, "gen-123");

        // Assert
        assertEquals("What is H2O?", result.getQuestion());
        assertEquals("Science", result.getCategory());
        assertEquals(Difficulty.MEDIUM, result.getDifficulty());
        assertEquals(Type.MULTIPLE, result.getType());
        assertEquals("gen-123", result.getGeneratedId());
        assertEquals(4, result.getAnswers().size());
        assertTrue(result.getAnswers().contains("Water"));
        assertTrue(result.getAnswers().contains("Oxygen"));
        assertTrue(result.getAnswers().contains("Hydrogen"));
        assertTrue(result.getAnswers().contains("Helium"));
    }

    @Test
    void isCorrectAnswer_returnsTrueWhenAnswerMatchesStoredValue() {
        // Arrange
        RedisService redisService = mock(RedisService.class);
        when(redisService.getCorrectAnswer("gen-1", "0")).thenReturn("Paris");

        TriviaService triviaService = new TriviaService(mock(org.springframework.web.reactive.function.client.WebClient.class), redisService);

        // Act
        Boolean result = triviaService.isCorrectAnswer("Paris", "gen-1", "0");

        // Assert
        assertTrue(result);
        verify(redisService).getCorrectAnswer("gen-1", "0");
    }

    @Test
    void isCorrectAnswer_returnsFalseWhenAnswerDoesNotMatchStoredValue() {
        // Arrange
        RedisService redisService = mock(RedisService.class);
        when(redisService.getCorrectAnswer("gen-1", "0")).thenReturn("London");

        TriviaService triviaService = new TriviaService(mock(org.springframework.web.reactive.function.client.WebClient.class), redisService);

        // Act
        Boolean result = triviaService.isCorrectAnswer("Paris", "gen-1", "0");

        // Assert
        assertFalse(result);
    }
}