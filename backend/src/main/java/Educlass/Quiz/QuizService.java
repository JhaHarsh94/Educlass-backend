package Educlass.Quiz;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpEntity.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class QuizService {
    @Value("${gemini.api.key}")
    private String apiKey;

    // A tool for making API calls (e.g., POST, GET) to other websites
    private final RestTemplate restTemplate = new RestTemplate();
    // A tool for converting Java objects TO JSON strings, and JSON strings BACK TO Java objects
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Ye line 'pro' model use karegi
    public List<QuizQuestion> generateQuiz(int noOfQuestion,String topic){
        // This is the Google API endpoint we need to call.
        // We use the 'pro' model and add our secret API key to the end.
        String apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-flash-lite-preview:generateContent?key=" + apiKey;
        
        // This is the instruction (prompt) we give to the AI.
        String prompt = "you are a quiz generator,Generate"+noOfQuestion +"multiple choice questions of mcq having 4 options on " + topic + "'.";

        String jsonSchema = """
        {
            "type": "ARRAY",
            "items": { "type": "OBJECT", "properties": { "question": { "type": "STRING" }, "options": { "type": "ARRAY", "items": { "type": "STRING" }, "minItems": 4, "maxItems": 4 }, "correctAnswerIndex": { "type": "NUMBER" } }, "required": ["question", "options", "correctAnswerIndex"] }
        }
        """;

        try{
            Map<String, Object> payload = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of(
                    "responseMimeType", "application/json", // Tell Gemini we want JSON
                    // We must convert our schema String into a Map for the payload
                    "responseSchema", objectMapper.readValue(jsonSchema, Map.class) 
                )
            );

            // 2. Set the HTTP Headers
            // We must tell Google's server that the data we are sending *is* JSON.
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // 3. Combine the payload and headers into one 'entity'
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

            // --- Part C: Call the API and Get Response ---

            // 4. This is the line that *actually* calls the Google API.
            // It sends our 'entity' (payload + headers) to the 'apiUrl'.
            // The "magic" is `GeminiResponse.class`. We tell Spring:
            // "When you get the JSON response, automatically convert it into our 'GeminiResponse' helper class."
            ResponseEntity<GeminiResponse> response = restTemplate.postForEntity(
                apiUrl, 
                entity, 
                GeminiResponse.class 
            );

            // 5. Get the Java object (auto-converted from JSON) from the response.
            GeminiResponse geminiResponse = response.getBody();

            // 6. This is our safety check.
            // If the response is empty OR the 'candidates' list is empty...
            if (geminiResponse == null || geminiResponse.candidates == null || geminiResponse.candidates.isEmpty()) {
                // ...check if it was blocked by safety settings...
                if (geminiResponse != null && geminiResponse.promptFeedback != null && geminiResponse.promptFeedback.blockReason != null) {
                    throw new RuntimeException("Prompt blocked by safety settings: " + geminiResponse.promptFeedback.blockReason);
                }
                // ...otherwise, it's just an unknown error.
                throw new RuntimeException("Received empty or invalid response from Gemini API.");
            }

            // 7. Get the actual quiz JSON text.
            // We dig into our helper classes: Response -> candidates list -> first item -> content -> parts list -> first item -> text
            String jsonText = geminiResponse.candidates.get(0).content.parts.get(0).text;

            // 8. Use ObjectMapper one last time.
            // This converts the 'jsonText' (which is a string *containing* our quiz)
            // into the final `List<QuizQuestion>` that our controller needs.
            return objectMapper.readValue(jsonText, new TypeReference<List<QuizQuestion>>() {});


        }catch(Exception e){
            e.printStackTrace();
            throw new RuntimeException("Failed to generate quiz: " + e.getMessage(), e);
        }

    }
    @JsonIgnoreProperties(ignoreUnknown = true) // Tells Jackson: "If you see extra fields, just ignore them."
    private static class GeminiResponse {
        public List<Candidate> candidates; // We only care about 'candidates'
        public PromptFeedback promptFeedback; // and 'promptFeedback' (for errors)
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Candidate {
        public Content content; // Inside 'candidates' we need 'content'
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Content {
        public List<Part> parts; // Inside 'content' we need 'parts'
    }

    @JsonIgnoreProperties(ignoreUnknown =true)
    private static class Part {
        public String text; // Inside 'parts' we finally get our 'text'
    }
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class PromptFeedback {
        public String blockReason; // Used for checking safety errors
    }

}
