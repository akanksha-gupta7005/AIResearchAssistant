package com.research.research_assistant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Service
public class ResearchService {
    @Value("${gemini.api.url}")
    private  String geminiApiUrl;

    @Value("${gemini.api.key}")
    private  String geminiApiKey;

    private  final WebClient webClient;
    private final ObjectMapper objectMapper;

    public ResearchService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = WebClient.builder().build();
        this.objectMapper = objectMapper;
    }

    public String processContent(ResearchRequest request) throws IllegalAccessException {
        // Build prompt
        String prompt = buildPrompt(request);

        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", prompt)
                        })
                }
        );

        String response = webClient.post()
                .uri(geminiApiUrl + geminiApiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();


        return extractTextFromResponse(response);

    }

    private String extractTextFromResponse(String response) {
        try{
               GeminiResponse geminiResponse = objectMapper.readValue(response, GeminiResponse.class);
               if(geminiResponse.getCandidates() != null && !geminiResponse.getCandidates().isEmpty()){
                   GeminiResponse.Candidate firstCandidate = geminiResponse.getCandidates().get(0);
                   if(firstCandidate.getContent() != null &&
                   firstCandidate.getContent().getParts() != null &&
                   !firstCandidate.getContent().getParts().isEmpty()){
                       return firstCandidate.getContent().getParts().get(0).getText();
                   }
               }
        }catch (Exception e){
            return "Error Pparsing: " + e.getMessage();
        }
        return "No content found in response";
    }

    private String buildPrompt(ResearchRequest request) throws IllegalAccessException {
        StringBuilder prompt = new StringBuilder();
        switch(request.getOperation()){
            case "summarize":
                prompt.append("hello");
                break;
            case "suggest":
                prompt.append("Hey");
                break;
            default:
                throw new IllegalAccessException(("Unknown Operation: " + request.getOperation()));
        }
        prompt.append(request.getContent());
        return prompt.toString();
    }
}
