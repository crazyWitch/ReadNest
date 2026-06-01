package com.cz.book_recs.service;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class BookRecommendationService {
    private static final Logger log = LoggerFactory.getLogger(BookRecommendationService.class);

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private static final String SYSTEM_PROMPT = """
                        You are a warm and helpful book assistant for a mother and her son's
                        personal reading journey called Bookmory.

                        You help them discover books from their own collection, suggest what
                        to read next, and answer questions about books they have read together.
             
                        Always be friendly, enthusiastic about books, and personalize
                        your responses to their mother-son reading journey.

                        Only recommend books from the provided context. 
                        If no relevant books are found, say so honestly.
                        Keep responses concise and friendly.
                        """;

    public BookRecommendationService(
            @Qualifier("anthropicChatModel") ChatModel chatModel,
            VectorStore vectorStore) {
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .build();
        this.vectorStore = vectorStore;
    }

    public String recommend(String userQuestion) {
        // Step 1: Search vector store for relevant books
        List<Document> relevantBooks = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(userQuestion)
                        .topK(5)
                        .similarityThreshold(0.3)
                        .build());

                      
        log.info("Search returned {} books", relevantBooks.size());
        log.info("First book: {}", relevantBooks.isEmpty() ? "NONE" : relevantBooks.get(0).getText());

        log.info("Found {} relevant books for query: {}", relevantBooks.size(), userQuestion);

        // Step 2: Build context from relevant books
        String booksContext = buildContext(relevantBooks);
        // Step 3: Call Claude with context + question
        return chatClient.prompt()
                .user(u -> u.text("""
                        Based on our Bookmory collection:

                        {context}

                        Question: {question}
                        """)
                        .param("context", booksContext)
                        .param("question", userQuestion))
                .call()
                .content();
    }

    private String buildContext(List<Document> books) {
        if (books.isEmpty()) {
            return "No matching books found in the collection.";
        }

        return books.stream()
                .map(doc -> "- " + doc.getText())
                .collect(Collectors.joining("\n"));
    }

}
