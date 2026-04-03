package quad.assignment.Model.Response;

import lombok.Data;
import quad.assignment.Model.CategoryModel;

import java.util.List;

@Data
public class CategoryResponseOpenTDB {
    private List<CategoryModel> trivia_categories;
}
