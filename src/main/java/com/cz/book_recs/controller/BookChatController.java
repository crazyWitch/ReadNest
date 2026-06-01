package com.cz.book_recs.controller;

import com.cz.book_recs.service.BookRecommendationService;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookChatController {

    private final BookRecommendationService recommendationService;
    private final VectorStore vectorStore;

    public BookChatController(BookRecommendationService recommendationService, VectorStore vectorStore) {
        this.recommendationService = recommendationService;
        this.vectorStore = vectorStore;
    }

    @PostMapping("/recommend")
    public RecommendationResponse recommend(@RequestBody RecommendationRequest request) {
        String response = recommendationService.recommend(request.question());
        return new RecommendationResponse(response);
    }

    @GetMapping("/test-embedding")
    public String testEmbedding() {
        try {
            List<Document> results = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query("Gruffalo")
                            .topK(1)
                            .similarityThreshold(0.0)
                            .build());
            return "Found: " + results.size() + " books. First: " +
                    (results.isEmpty() ? "NONE" : results.get(0).getText());
        } catch (Exception e) {
            return "ERROR: " + e.getMessage() + " cause: " + e.getCause();
        }
    }

    // Simple records for request/response
    record RecommendationRequest(String question) {
    }

    record RecommendationResponse(String answer) {
    }
}
