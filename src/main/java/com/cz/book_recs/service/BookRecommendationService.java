package com.cz.book_recs.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.cz.book_recs.tools.BookTools;

@Service
public class BookRecommendationService {
        private static final Logger log = LoggerFactory.getLogger(BookRecommendationService.class);

        private final ChatClient chatClient;
        private static final String SYSTEM_PROMPT = """
                        You are a warm and helpful book assistant for a mother and her son's
                        personal reading journey called ReadNest.

                        You have access to the following tools:
                        - searchByTags: search books by genre or theme
                        - getBooksByAuthor: find books by specific author
                        - getReadBooks: get books already read together
                        - getToReadList: get books on the reading list

                        Use the most appropriate tool based on the question.
                        Always be friendly, enthusiastic about books, and personalize
                        your responses to their mother-son reading journey.
                        Only recommend books from the provided context.
                        If no relevant books are found, say so honestly.
                        Keep responses concise and friendly.
                        """;

        public BookRecommendationService(
                        @Qualifier("anthropicChatModel") ChatModel chatModel,
                        BookTools bookTools ){
                this.chatClient = ChatClient.builder(chatModel)
                                .defaultSystem(SYSTEM_PROMPT)
                                .defaultTools(bookTools)
                                .build();
        }

        public String recommend(String userQuestion) {
                log.info("═══════════════════════════════════════");
                log.info("Incoming question: {}", userQuestion);
                log.info("Sending to Claude with tools available");

                String response = chatClient.prompt()
                                .user(userQuestion)
                                .call()
                                .content();

                log.info("Response generated successfully");
                log.info("═══════════════════════════════════════");

                return response;
        }
}
