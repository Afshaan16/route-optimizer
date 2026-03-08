package com.routeoptimizer.service;

import com.routeoptimizer.dto.RouteDto;
import com.routeoptimizer.model.ConflictZone;
import com.routeoptimizer.model.SupplyRoute;
import com.routeoptimizer.repository.ConflictZoneRepository;
import com.routeoptimizer.repository.SupplyRouteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GeminiAiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiAiService.class);

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final WebClient webClient;
    private final SupplyRouteRepository routeRepository;
    private final ConflictZoneRepository conflictZoneRepository;

    public GeminiAiService(SupplyRouteRepository routeRepository,
                           ConflictZoneRepository conflictZoneRepository) {
        this.routeRepository = routeRepository;
        this.conflictZoneRepository = conflictZoneRepository;
        this.webClient = WebClient.builder()
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public RouteDto.ChatResponse chat(RouteDto.ChatRequest request) {
        long start = Instant.now().toEpochMilli();

        // Validate API key
        if (apiKey == null || apiKey.isEmpty() || apiKey.startsWith("AIzaSy-YOUR")) {
            log.error("Gemini API key is not configured!");
            return RouteDto.ChatResponse.builder()
                    .reply("API key not configured. Please set gemini.api.key in application.properties.")
                    .model("gemini-1.5-flash")
                    .responseTimeMs(0L)
                    .build();
        }

        log.info("Using Gemini API, key prefix: {}", apiKey.substring(0, Math.min(10, apiKey.length())));

        // Build full conversation text with system prompt
        String systemPrompt = buildSystemPrompt();

        // Gemini uses a different format — combine system prompt + conversation into contents
        List<Map<String, Object>> contents = new ArrayList<>();

        // Add system prompt as first user message
        Map<String, Object> systemMsg = new HashMap<>();
        systemMsg.put("role", "user");
        systemMsg.put("parts", Collections.singletonList(Map.of("text", systemPrompt)));
        contents.add(systemMsg);

        // Add model acknowledgement
        Map<String, Object> modelAck = new HashMap<>();
        modelAck.put("role", "model");
        modelAck.put("parts", Collections.singletonList(Map.of("text", "Understood. I am ATLAS, ready to provide route analysis.")));
        contents.add(modelAck);

        // Add actual conversation messages
        for (RouteDto.ChatRequest.Message m : request.getMessages()) {
            Map<String, Object> msg = new HashMap<>();
            // Gemini uses "user" and "model" (not "assistant")
            msg.put("role", m.getRole().equals("assistant") ? "model" : "user");
            msg.put("parts", Collections.singletonList(Map.of("text", m.getContent())));
            contents.add(msg);
        }

        // Build Gemini request body
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("contents", contents);

        // Generation config
        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("maxOutputTokens", 1024);
        generationConfig.put("temperature", 0.7);
        body.put("generationConfig", generationConfig);

        //String fullUrl = apiUrl + "?key=" + apiKey;
        String fullUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + apiKey;
        try {
            Map<String, Object> response = webClient.post()
                    .uri(fullUrl)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            String reply = extractReply(response);
            long elapsed = Instant.now().toEpochMilli() - start;
            log.info("Gemini responded in {}ms", elapsed);

            return RouteDto.ChatResponse.builder()
                    .reply(reply)
                    .model("gemini-1.5-flash")
                    .responseTimeMs(elapsed)
                    .build();

        } catch (WebClientResponseException e) {
            log.error("Gemini API HTTP {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return RouteDto.ChatResponse.builder()
                    .reply("ATLAS error: " + e.getStatusCode() + " — " + e.getResponseBodyAsString())
                    .model("gemini-1.5-flash")
                    .responseTimeMs(Instant.now().toEpochMilli() - start)
                    .build();

        } catch (Exception e) {
            log.error("Unexpected Gemini API error: {}", e.getMessage(), e);
            return RouteDto.ChatResponse.builder()
                    .reply("ATLAS system error: " + e.getMessage())
                    .model("gemini-1.5-flash")
                    .responseTimeMs(Instant.now().toEpochMilli() - start)
                    .build();
        }
    }

    private String buildSystemPrompt() {
        List<SupplyRoute> routes = routeRepository.findAllOrderByRiskAsc();
        List<ConflictZone> zones = conflictZoneRepository.findByIsActiveTrue();

        StringBuilder sb = new StringBuilder();
        sb.append("You are ATLAS — an elite AI supply chain route advisor specializing in conflict-zone logistics. ");
        sb.append("Respond in concise tactical language. Use bullet points for recommendations. ");
        sb.append("Always mention risk scores when discussing routes.\n\n");

        sb.append("=== ACTIVE SUPPLY ROUTES ===\n");
        for (SupplyRoute r : routes) {
            sb.append(String.format("• %s | %s to %s | Status: %s | Risk: %d%% | Mode: %s | %s | %s\n",
                    r.getName(), r.getOrigin(), r.getDestination(),
                    r.getStatus().name().toUpperCase(), r.getRiskScore(),
                    r.getTransportMode(), r.getDistance(), r.getEstimatedTime()));
        }

        sb.append("\n=== ACTIVE CONFLICT ZONES ===\n");
        for (ConflictZone z : zones) {
            sb.append(String.format("• %s | Severity: %s | Radius: %dkm\n",
                    z.getName(), z.getSeverity().name().toUpperCase(), z.getRadiusKm()));
        }

        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private String extractReply(Map<String, Object> response) {
        if (response == null) return "No response from Gemini.";
        try {
            // Gemini response structure:
            // { "candidates": [ { "content": { "parts": [ { "text": "..." } ] } } ] }
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
            if (candidates != null && !candidates.isEmpty()) {
                Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                if (content != null) {
                    List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                    if (parts != null && !parts.isEmpty()) {
                        Object text = parts.get(0).get("text");
                        return text != null ? text.toString() : "Empty response.";
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error parsing Gemini response: {}", e.getMessage());
        }
        return "Unable to parse Gemini response.";
    }
}
