package com.distribuida.app.recommend.servicios;

import com.distribuida.app.recommend.config.OpenAiConfig;
import com.distribuida.app.recommend.dto.BookRecDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import jakarta.inject.Singleton;

import java.util.List;
import java.util.Map;

@Singleton
public class BooksAiServiceImpl implements BooksAiService {

    private final HttpClient httpClient;
    private final OpenAiConfig openAiConfig;
    private final ObjectMapper objectMapper;

    public BooksAiServiceImpl(HttpClient httpClient, OpenAiConfig openAiConfig, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.openAiConfig = openAiConfig;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<BookRecDto> recomendar(String title) {
        String promptText = """
                Recomienda 2 libros para alguien que le interesa %s.
                Devuelve exclusivamente un JSON con el siguiente formato:
                [
                    {
                         "titulo": "..",
                         "isbn": "...",
                         "editorial": "...",
                         "descripcion": "..."
                     }
                ]
                No agregues texto explicativo ni texto adicional.
                """.formatted(title);

        try {
            // Construir request a OpenAI/Ollama
            Map<String, Object> requestBody = Map.of(
                    "model", openAiConfig.getModel(),
                    "messages", List.of(
                            Map.of("role", "user", "content", promptText)
                    ),
                    "temperature", 0.7
            );

            String jsonBody = objectMapper.writeValueAsString(requestBody);

            HttpRequest<?> request = HttpRequest.POST(openAiConfig.getBaseUrl() + "/v1/chat/completions", jsonBody)
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + openAiConfig.getApiKey());

            HttpResponse<String> response = httpClient.toBlocking().exchange(request, String.class);

            if (response.getStatus().getCode() >= 200 && response.getStatus().getCode() < 300) {
                String responseBody = response.body();
                // Parsear respuesta y extraer contenido del mensaje
                Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");

                if (!choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    String content = (String) message.get("content");

                    // Parsear JSON de libros recomendados
                    List<BookRecDto> books = objectMapper.readValue(content,
                            objectMapper.getTypeFactory().constructCollectionType(List.class, BookRecDto.class));
                    return books;
                }
            }

            return List.of();
        } catch (Exception e) {
            System.err.println("Error al llamar OpenAI/Ollama: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
}
