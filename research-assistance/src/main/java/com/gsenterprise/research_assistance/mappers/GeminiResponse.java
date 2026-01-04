package com.gsenterprise.research_assistance.mappers;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeminiResponse {
    @JsonProperty("candidates")
    private List<Candidates> candidates;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Candidates {
        @JsonProperty("content")
        private Content content;
    }
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Content{
        @JsonProperty("parts")
        private List<Parts> parts;
    }
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Parts{
        @JsonProperty("text")
        private String text;
    }
}
