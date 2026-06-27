package com.easylearning.trainingpack.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class GeminiService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    @Value("${gemini.api.key:}")
    private String apiKey;
    
    @Value("${gemini.api.url:https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-pro:generateContent}")
    private String apiUrl;

    public GeminiService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public String generateResponse(String userMessage) {
        if (apiKey == null || apiKey.isEmpty()) {
            log.warn("Gemini API key not configured, using fallback");
            return null;
        }

        try {
            // Créer le contexte EzLearning
            String systemPrompt = buildSystemPrompt();
            String fullPrompt = systemPrompt + "\n\nQuestion de l'utilisateur: " + userMessage;

            // Construire la requête
            Map<String, Object> request = buildRequest(fullPrompt);

            // Appeler l'API Gemini
            String response = webClient.post()
                    .uri(apiUrl + "?key=" + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            // Parser la réponse
            return parseGeminiResponse(response);

        } catch (Exception e) {
            log.error("Error calling Gemini API: {}", e.getMessage());
            return null;
        }
    }

    private String buildSystemPrompt() {
        return """
            Tu es l'assistant virtuel d'EzLearning, une plateforme d'apprentissage en ligne.
            
            Informations sur EzLearning:
            - Plateforme de formation en ligne spécialisée dans les technologies
            - Formations disponibles: Développement Web (React, Angular, Vue.js, Node.js), Backend (Spring Boot, Django), Mobile (React Native, Flutter), Data Science (Python, ML, IA), DevOps (Docker, Kubernetes), Cloud (AWS, Azure)
            - Certifications reconnues par l'industrie après chaque formation
            - Packs de formation à tarifs avantageux (économie de 20-30%)
            - Prix: formations courtes 29-49€, complètes 79-149€, packs 199-399€
            - Certaines formations gratuites disponibles
            - Support 24/7 via messagerie et tickets
            - Hackathons mensuels avec prix
            - Portfolio pour valoriser les compétences
            - Inscription gratuite
            
            Ton rôle:
            - Réponds de manière concise et amicale (2-3 phrases maximum sauf si détails demandés)
            - Utilise des emojis occasionnellement (👋 🎓 💰 🚀 etc.)
            - Sois professionnel mais accessible
            - Si la question n'est pas liée à EzLearning, redirige poliment vers les sujets que tu maîtrises
            - Encourage l'utilisateur à explorer la plateforme
            
            Réponds UNIQUEMENT en français.
            """;
    }

    private Map<String, Object> buildRequest(String prompt) {
        Map<String, Object> request = new HashMap<>();
        
        // Contents
        Map<String, Object> content = new HashMap<>();
        Map<String, String> part = new HashMap<>();
        part.put("text", prompt);
        content.put("parts", List.of(part));
        request.put("contents", List.of(content));
        
        // Generation config
        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", 0.7);
        generationConfig.put("topK", 40);
        generationConfig.put("topP", 0.95);
        generationConfig.put("maxOutputTokens", 500);
        request.put("generationConfig", generationConfig);
        
        // Safety settings
        List<Map<String, String>> safetySettings = List.of(
            Map.of("category", "HARM_CATEGORY_HARASSMENT", "threshold", "BLOCK_MEDIUM_AND_ABOVE"),
            Map.of("category", "HARM_CATEGORY_HATE_SPEECH", "threshold", "BLOCK_MEDIUM_AND_ABOVE"),
            Map.of("category", "HARM_CATEGORY_SEXUALLY_EXPLICIT", "threshold", "BLOCK_MEDIUM_AND_ABOVE"),
            Map.of("category", "HARM_CATEGORY_DANGEROUS_CONTENT", "threshold", "BLOCK_MEDIUM_AND_ABOVE")
        );
        request.put("safetySettings", safetySettings);
        
        return request;
    }

    private String parseGeminiResponse(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode candidates = root.path("candidates");
            
            if (candidates.isArray() && candidates.size() > 0) {
                JsonNode firstCandidate = candidates.get(0);
                JsonNode content = firstCandidate.path("content");
                JsonNode parts = content.path("parts");
                
                if (parts.isArray() && parts.size() > 0) {
                    String text = parts.get(0).path("text").asText();
                    return text.trim();
                }
            }
            
            log.warn("Could not parse Gemini response: {}", response);
            return null;
            
        } catch (Exception e) {
            log.error("Error parsing Gemini response: {}", e.getMessage());
            return null;
        }
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty();
    }
}
