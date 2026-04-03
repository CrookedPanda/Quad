package quad.assignment.Model.Response;

import lombok.Data;

import java.util.List;

@Data
public class TriviaResponse {
    private Integer response_code;
    private List<TriviaQuestionsResponse> results;
}
