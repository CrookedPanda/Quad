package quad.assignment.Service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import quad.assignment.Model.CategoryModel;
import quad.assignment.Model.QuestionDisplayModel;
import quad.assignment.Model.Request.TriviaRequest;
import quad.assignment.Model.Response.CategoryResponseOpenTDB;
import quad.assignment.Model.Response.TriviaQuestionsResponse;
import quad.assignment.Model.Response.TriviaResponse;
import quad.assignment.Model.TriviaQuestionModel;
import quad.assignment.Advice.GlobalExceptionHandler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
public class TriviaService {

    private final WebClient webClient;
    private final RedisService redisService;

    public TriviaService(WebClient webClient, RedisService redisService){
        this.webClient = webClient;
        this.redisService = redisService;
    }

    public List<CategoryModel> getTriviaCategory(){
        return webClient.get()
                .uri("/api_category.php")
                .retrieve()
                .bodyToMono(CategoryResponseOpenTDB.class)
                .map(CategoryResponseOpenTDB::getTrivia_categories)
                .block();
    }

    public List<QuestionDisplayModel> getTriviaQuestions(TriviaRequest request) {
        String url = urlBuilder(request);
        List<TriviaQuestionModel> triviaQuestionModelList = webClient.get()
                .uri(url)
                .retrieve()
                .onStatus(
                        status -> status.value() == 429,
                        response -> Mono.error(new RuntimeException("API limiet van 1 request per 5 seconde bereikt."))
                )
                .bodyToMono(TriviaResponse.class)
                .map(TriviaResponse::getResults)
                .map(results -> results.stream()
                        .map(this::buildTriviaQuestionModel)
                        .collect(Collectors.toList()))
                .block();

        List<QuestionDisplayModel> questionDisplayModelList = new ArrayList<>();
        Integer currentQuestion = 0;
        String generatedId = UUID.randomUUID().toString();

        for (TriviaQuestionModel triviaQuestionModel : triviaQuestionModelList){
            redisService.saveCorrectAnswer(generatedId, currentQuestion.toString(), triviaQuestionModel.getCorrect_answer());
            questionDisplayModelList.add(mapTriviaQuestions(triviaQuestionModel, generatedId));
            currentQuestion++;
        }

        return questionDisplayModelList;
    }

    public QuestionDisplayModel mapTriviaQuestions(TriviaQuestionModel triviaQuestionModel, String generatedId) {
        QuestionDisplayModel questionDisplayModel = new QuestionDisplayModel();
        questionDisplayModel.setQuestion(triviaQuestionModel.getQuestion());
        questionDisplayModel.setCategory(triviaQuestionModel.getCategory());
        questionDisplayModel.setDifficulty(triviaQuestionModel.getDifficulty());
        questionDisplayModel.setType(triviaQuestionModel.getType());
        questionDisplayModel.setGeneratedId(generatedId);

        List<String> answers = new ArrayList<>();
        answers.add(triviaQuestionModel.getCorrect_answer());
        answers.addAll(triviaQuestionModel.getIncorrect_answers());
        Collections.shuffle(answers);
        questionDisplayModel.setAnswers(answers);

        return questionDisplayModel;
    }

    public Boolean isCorrectAnswer(String answer, String generatedId, String questionId) {
        String correctAnswer = redisService.getCorrectAnswer(generatedId, questionId);
        return answer.equals(correctAnswer);
    }

    private String urlBuilder(TriviaRequest request){
        String triviaUrl = "/api.php?amount=" + request.getAmount();
        if(request.getCategory() != null){
            triviaUrl += "&category=" + request.getCategory();
        }
        if(request.getDifficulty() != null){
            triviaUrl += "&difficulty=" + request.getDifficulty().toString().toLowerCase();
        }
        if(request.getEncoding() != null){
            triviaUrl += "&encoding=" + request.getEncoding().toString().toLowerCase();
        }
        if(request.getType() != null){
            triviaUrl += "&type=" + request.getType().toString().toLowerCase();
        }
        return triviaUrl;
    }

    private TriviaQuestionModel buildTriviaQuestionModel(TriviaQuestionsResponse item) {
        TriviaQuestionModel model = new TriviaQuestionModel();
        model.setType(quad.assignment.Enum.Type.valueOf(item.getType().toUpperCase()));
        model.setDifficulty(quad.assignment.Enum.Difficulty.valueOf(item.getDifficulty().toUpperCase()));
        model.setCategory(item.getCategory());
        model.setQuestion(item.getQuestion());
        model.setCorrect_answer(item.getCorrect_answer());
        model.setIncorrect_answers(item.getIncorrect_answers());
        return model;
    }


}
