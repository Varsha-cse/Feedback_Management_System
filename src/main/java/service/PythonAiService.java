package com.ifet.feedback.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.Map;

@Service
public class PythonAiService {

    private final RestClient restClient;

    public PythonAiService() {
        this.restClient = RestClient.builder()
                .baseUrl("http://127.0.0.1:8000")
                .build();
    }

    public Map analyzeFeedback(String comments, String course) {

        Map<String, Object> request = Map.of(
                "comments", comments,
                "course", course
        );

        return restClient.post()
                .uri("/analyze")
                .body(request)
                .retrieve()
                .body(Map.class);
    }
}