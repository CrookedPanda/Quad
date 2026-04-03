package quad.assignment.Model.Request;

import lombok.Data;
import org.jetbrains.annotations.NotNull;
import quad.assignment.Enum.*;

@Data
public class TriviaRequest {
    @NotNull
    private Integer amount;
    private Integer category;
    private Difficulty difficulty;
    private Encoding encoding;
    private Type type;
}
