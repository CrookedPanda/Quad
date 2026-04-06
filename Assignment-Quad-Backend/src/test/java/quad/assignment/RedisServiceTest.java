package quad.assignment.Service;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RedisServiceTest {

    @Test
    void saveAndStoreCorrectAnswerRedis() {
        // Arrange
        RedisTemplate<String, Object> redisTemplate = mock(RedisTemplate.class);
        ValueOperations<String, Object> valueOperations = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        RedisService redisService = new RedisService(redisTemplate);

        // Act
        redisService.saveCorrectAnswer("gen-1", "0", "Paris");

        // Assert
        verify(valueOperations).set("trivia:answer:gen-10", "Paris");
    }

    @Test
    void getCorrectAnswerRedis() {
        // Arrange
        RedisTemplate<String, Object> redisTemplate = mock(RedisTemplate.class);
        ValueOperations<String, Object> valueOperations = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("trivia:answer:gen-10")).thenReturn("Paris");

        RedisService redisService = new RedisService(redisTemplate);

        // Act
        String result = redisService.getCorrectAnswer("gen-1", "0");

        // Assert
        assertEquals("Paris", result);
        verify(valueOperations).get("trivia:answer:gen-10");
    }

    @Test
    void getCorrectAnswerAsNull() {
        // Arrange
        RedisTemplate<String, Object> redisTemplate = mock(RedisTemplate.class);
        ValueOperations<String, Object> valueOperations = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("trivia:answer:gen-10")).thenReturn(null);

        RedisService redisService = new RedisService(redisTemplate);

        // Act
        String result = redisService.getCorrectAnswer("gen-1", "0");

        // Assert
        assertNull(result);
    }

    @Test
    void deleteQuestionAndAnswer() {
        // Arrange
        RedisTemplate<String, Object> redisTemplate = mock(RedisTemplate.class);
        RedisService redisService = new RedisService(redisTemplate);

        // Act
        redisService.deleteQuestion("gen-1", "0");

        // Assert
        verify(redisTemplate).delete("trivia:answer:gen-10");
    }
}