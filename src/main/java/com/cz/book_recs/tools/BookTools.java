package com.cz.book_recs.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class BookTools {

    private static final Logger log = LoggerFactory.getLogger(BookTools.class);
    private final VectorStore vectorStore;

    public BookTools(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Tool(description = "Search books by tag or genre like friendship, animals, space, adventure")
    public String searchByTags(String tag) {
        log.info("Tool selected by Claude: searchByTags");
        log.info("Searching for tag: {}", tag);

        List<Document> books = vectorStore.similaritySearch(
            SearchRequest.builder()
                .query(tag)
                .topK(5)
                .similarityThreshold(0.3)
                .build()
        );

        log.info("Found {} books for tag: {}", books.size(), tag);
        return books.isEmpty() ? "No books found with tag: " + tag :
            books.stream()
                .map(doc -> "- " + doc.getText())
                .collect(Collectors.joining("\n"));
    }

    @Tool(description = "Find books by a specific author name")
    public String getBooksByAuthor(String author) {
        log.info("Tool selected by Claude: getBooksByAuthor");
        log.info("Searching for author: {}", author);

        List<Document> books = vectorStore.similaritySearch(
            SearchRequest.builder()
                .query("Author: " + author)
                .topK(10)
                .similarityThreshold(0.3)
                .build()
        );

        List<Document> filtered = books.stream()
            .filter(doc -> doc.getText()
                .toLowerCase()
                .contains(author.toLowerCase()))
            .collect(Collectors.toList());

        log.info("Found {} books by author: {}", filtered.size(), author);
        return filtered.isEmpty() ? "No books found by: " + author :
            filtered.stream()
                .map(doc -> "- " + doc.getText())
                .collect(Collectors.joining("\n"));
    }

    @Tool(description = "Get books that mother and son have already read together, completed books, finished books")
    public String getReadBooks(String query) {
        log.info("Tool selected by Claude: getReadBooks");

        List<Document> allBooks = vectorStore.similaritySearch(
            SearchRequest.builder()
                .query("read completed finished")
                .topK(50)
                .similarityThreshold(0.0)
                .build()
        );

        List<Document> readBooks = allBooks.stream()
            .filter(doc -> doc.getText().contains("I've read it all!"))
            .collect(Collectors.toList());

        log.info("Found {} read books", readBooks.size());
        return readBooks.isEmpty() ? "No books marked as read yet." :
            "Books we have read together:\n" +
            readBooks.stream()
                .map(doc -> "- " + doc.getText())
                .collect(Collectors.joining("\n"));
    }

    @Tool(description = "Get books on the reading list, books to read next, unread books, future reads")
    public String getToReadList(String query) {
        log.info("Tool selected by Claude: getToReadList");

        List<Document> allBooks = vectorStore.similaritySearch(
            SearchRequest.builder()
                .query("to read next")
                .topK(50)
                .similarityThreshold(0.0)
                .build()
        );

        List<Document> toReadBooks = allBooks.stream()
            .filter(doc -> doc.getText().contains("To read"))
            .collect(Collectors.toList());

        log.info("Found {} books on reading list", toReadBooks.size());
        return toReadBooks.isEmpty() ? "No books in the to-read list." :
            "Books on our reading list:\n" +
            toReadBooks.stream()
                .map(doc -> "- " + doc.getText())
                .collect(Collectors.joining("\n"));
    }
}