package com.gsenterprise.research_assistance.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.gsenterprise.research_assistance.mappers.ResearchRequest;
import com.gsenterprise.research_assistance.service.ResearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/research/v1")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class ResearchController {

    private final ResearchService researchService;

    private final Logger log = LoggerFactory.getLogger(ResearchController.class);

    @PostMapping("/process")
    public Mono<ResponseEntity<String>> processContent(
            @RequestBody ResearchRequest researchRequest) throws JsonProcessingException {
        log.info("Research Request received: {}", researchRequest);

        return researchService.processContent(researchRequest)
                .map(ResponseEntity::ok)
                .doOnSuccess(res -> log.info("Gemini response sent to client."))
                .onErrorResume(ex -> {
                    log.error("Gemini processing failed.", ex);
                    return Mono.just(ResponseEntity.internalServerError().body("Error while processing the request."));
                });

    }

}
