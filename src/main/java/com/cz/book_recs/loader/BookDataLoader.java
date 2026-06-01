package com.cz.book_recs.loader;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class BookDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BookDataLoader.class);
    private final VectorStore vectorStore;

    public BookDataLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {

            // Check if data already loaded
        List<Document> existing = vectorStore.similaritySearch(
        SearchRequest.builder()
            .query("book")
            .topK(1)
            .build()
        );

        
        if (!existing.isEmpty()) {
            log.info("Books already loaded, skipping...");
            return;
        }
        log.info("Loading Bookmory data into vector store...");

        List<Document> documents = loadBooksFromExcel();
        vectorStore.add(documents);

        log.info("Loaded {} books into vector store", documents.size());
    }

    private List<Document> loadBooksFromExcel() throws Exception {
        List<Document> documents = new ArrayList<>();

        try (InputStream is = getClass().getResourceAsStream("/data/Bookmory.xlsx");
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            boolean firstRow = true;

            for (Row row : sheet) {
                if (firstRow) {
                    firstRow = false;
                    continue; // skip header
                }

                String title = getCellValue(row, 0);
                String author = getCellValue(row, 1);
                String tags = getCellValue(row, 10);
                String status = getCellValue(row, 13);
                

                if (title == null || title.isBlank()) continue;

                // Build rich text for embedding
                String content = String.format(
                    "Title: %s. Author: %s. Tags: %s. Status: %s. Language mix: English and Polish books.",
                    title, author, tags, status
                );

                Document doc = new Document(
                    content,
                    Map.of(
                        "title", title,
                        "author", author != null ? author : "",
                        "tags", tags != null ? tags : "",
                        "status", status != null ? status : ""
                    )
                );

                documents.add(doc);
            }
        }
        return documents;
    }

    private String getCellValue(Row row, int index) {
        Cell cell = row.getCell(index);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((int) cell.getNumericCellValue());
            default -> "";
        };
    }
}
