package quad.assignment.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class WebclientConfig {
    @Value("${TRIVIA_URL}")
    private String baseUrl;

    @Bean
    public WebClient createWebClient() {
        try {
            return WebClient.builder()
                    .baseUrl(baseUrl)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Error configuring WebClient", e);
        }
    }
}
