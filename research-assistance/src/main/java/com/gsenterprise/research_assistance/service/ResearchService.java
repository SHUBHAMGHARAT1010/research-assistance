package com.gsenterprise.research_assistance.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsenterprise.research_assistance.mappers.GeminiResponse;
import com.gsenterprise.research_assistance.mappers.ResearchRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ResearchService {

    private final Logger log = LoggerFactory.getLogger(ResearchService.class);

    @Value("${gemini.api.url}")
    private String geminiAPIURL;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private final WebClient webClient;

    private final ObjectMapper objectMapper;

    public ResearchService(WebClient webClient, ObjectMapper mapper) {
        this.webClient = webClient;
        this.objectMapper = mapper;
    }


    public Mono<String> processContent(ResearchRequest researchRequest) throws JsonProcessingException {

        log.info("processing the Gemini API request.");

        Objects.requireNonNull(researchRequest, "ReSearchRequest must not be null");
        Objects.requireNonNull(researchRequest.getOperation(), "Operation must not be null");
        Objects.requireNonNull(researchRequest.getContent(), "Content must not be null");
        //build the prompt


        String prompt = buildPrompt(researchRequest);
        log.info("Got the prompt : " + prompt);

        // query the AI model API

        log.info("Creating the request body");
        Map<String, Object> requestBody = Map.of("contents", new Object[]{Map.of("parts", new Object[]{Map.of("text", prompt)

        })});

        log.info("request body {}: " + objectMapper.writeValueAsString(requestBody));
        //parse the response

        log.info("connecting to the Gemini endPoint : " + geminiAPIURL);


//        String response = webClient.post().uri(geminiAPIURL + "?key=" + geminiApiKey)
//                .bodyValue(requestBody).retrieve().bodyToMono(String.class)
//                .block();

        log.info("Received the response from Gemini endPoint : ");
        return webClient.post().uri(geminiAPIURL + "?key=" + geminiApiKey).bodyValue(requestBody).retrieve().bodyToMono(String.class).map(this::extractTextFromResponse);

    }

    public String extractTextFromResponse(String response) {
        log.info("Gemini response : " + response);
        log.info("Parsing the response.");
        try {

            GeminiResponse geminiResponse = objectMapper.readValue(response, GeminiResponse.class);

            log.info("Mapped GeminiResponse object: {}", geminiResponse);
            List<GeminiResponse.Candidates> candidate=geminiResponse.getCandidates();
            log.info("Candidates object: {}", candidate);


            log.info("Gemini response text : " + geminiResponse.getCandidates().getFirst().getContent().getParts().getFirst().getText());
            if (candidate == null || geminiResponse.getCandidates().isEmpty()) {
                log.error("Gemini returned no candidates. Raw response: {}", response);
                return "Gemini returned no candidates";
            }

            GeminiResponse.Candidates firstCandidate = geminiResponse.getCandidates().getFirst();

            if (firstCandidate.getContent() == null || firstCandidate.getContent().getParts() == null || firstCandidate.getContent().getParts().isEmpty()) {

                log.error("Gemini candidate content is empty. Raw response: {}", response);
                return "Gemini response content is empty";
            }

            String text = firstCandidate.getContent().getParts().getFirst().getText();
            log.info("Gemini Response extracted successfully.");
            return text;

        } catch (Exception e) {
            return "Error Parsing : " + e.getMessage();
        }
    }


    private String buildPrompt(ResearchRequest researchRequest) {

        log.info("getting for the prompt.");
        StringBuilder prompt = new StringBuilder();

        switch (researchRequest.getOperation().toLowerCase()) {

            case "summarize":
                prompt.append("Provide the clear and concise summary of the following text in few sentence :\n\n");
                break;

            case "suggest":
                prompt.append("Based on the following content: suggest the related topic and format the response with the bullet points :\n\n");
                break;
            default:
                throw new IllegalArgumentException("UNKNOWN OPERATION" + researchRequest.getOperation());

        }

        prompt.append(researchRequest.getContent());

        return prompt.toString();
    }

}
