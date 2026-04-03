package quad.assignment.Service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisService {
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String KEY_PREFIX = "trivia:answer:";

    public RedisService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void saveCorrectAnswer(String generatedId, String questionId, String correctAnswer) {
        redisTemplate.opsForValue().set(
                KEY_PREFIX + generatedId + questionId,
                correctAnswer
        );
    }

    public String getCorrectAnswer(String generatedId, String questionId) {
        Object value = redisTemplate.opsForValue().get(KEY_PREFIX + generatedId + questionId);
        return value == null ? null : value.toString();
    }

    public void deleteQuestion(String generatedId, String questionId) {
        redisTemplate.delete(KEY_PREFIX + generatedId + questionId);
    }
}
