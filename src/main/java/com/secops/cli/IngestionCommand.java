package com.secops.cli;

import com.secops.model.MaliciousActivityRecord;
import com.secops.util.CsvParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Predicate;
import java.util.stream.Stream;

@Slf4j
@Component
@Command(
    name = "ingest",
    description = "Ingest malicious activity logs from CSV file",
    mixinStandardHelpOptions = true,
    version = "1.0.0"
)
public class IngestionCommand implements Callable<Integer> {
    private static final String API_URL = "http://localhost:8080";

    @Parameters(index = "0", description = "Path to the CSV file")
    private File csvFile;

    @Option(names = {"-s", "--source"}, description = "Filter by source")
    private String sourceFilter;

    @Option(names = {"-c", "--category"}, description = "Filter by category")
    private String categoryFilter;

    @Option(names = {"-a", "--asset"}, description = "Filter by asset name")
    private String assetFilter;

    @Value("${services.auth.header:eye-am-hiring}")
    private String authHeader;

    @Override
    public Integer call() throws Exception {
        if (!csvFile.exists()) {
            log.error("File not found: {}", csvFile.getAbsolutePath());
            return 1;
        }

        log.info("Reading CSV file: {}", csvFile.getName());
        
        Predicate<MaliciousActivityRecord> filter = buildFilter();
        
        List<MaliciousActivityRecord> records;
        try {
            records = CsvParser.parseFile(csvFile.getAbsolutePath(), filter);
        } catch (Exception e) {
            log.error("Error parsing CSV: {}", e.getMessage());
            return 1;
        }

        if (records.isEmpty()) {
            log.warn("No records found matching criteria");
            return 0;
        }

        log.info("Loaded {} record(s)", records.size());
        logActiveFilters();

        log.info("Sending records to API: {}/api/v1/ingest", API_URL);
        
        try {
            Map<String, Object> response = sendToApi(records);
            
            log.info("Ingestion successful - Status: {}, Received: {}, Processed: {}", 
                    response.get("status"),
                    response.get("recordsReceived"),
                    response.get("recordsProcessed"));
            
            return 0;
        } catch (Exception e) {
            log.error("API error: {}", e.getMessage());
            return 1;
        }
    }

    private Map<String, Object> sendToApi(List<MaliciousActivityRecord> records) {
        WebClient webClient = WebClient.builder()
                .baseUrl(API_URL)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();

        return webClient.post()
                .uri("/api/v1/ingest")
                .bodyValue(records)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    private Predicate<MaliciousActivityRecord> buildFilter() {
        return Stream.of(
                createSourceFilter(),
                createCategoryFilter(),
                createAssetFilter()
        )
        .filter(Objects::nonNull)
        .reduce(Predicate::and)
        .orElse(null);
    }

    private Predicate<MaliciousActivityRecord> createSourceFilter() {
        if (sourceFilter == null) return null;
        return record -> matchesIgnoreCase(record.getSource(), sourceFilter);
    }

    private Predicate<MaliciousActivityRecord> createCategoryFilter() {
        if (categoryFilter == null) return null;
        return record -> matchesIgnoreCase(record.getCategory(), categoryFilter);
    }

    private Predicate<MaliciousActivityRecord> createAssetFilter() {
        if (assetFilter == null) return null;
        return record -> matchesIgnoreCase(record.getAssetName(), assetFilter);
    }

    private boolean matchesIgnoreCase(String value, String filter) {
        return value != null && value.toLowerCase().contains(filter.toLowerCase());
    }

    private void logActiveFilters() {
        if (sourceFilter != null || categoryFilter != null || assetFilter != null) {
            log.info("Active filters - Source: {}, Category: {}, Asset: {}", 
                    sourceFilter, categoryFilter, assetFilter);
        }
    }
}
