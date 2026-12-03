import java.util.List;



//as per SDD, no attributes, with the one method "getRecommendations"

public interface RecommendationInterface {
    List<Movie> getRecommendations(int maxResults);
}
