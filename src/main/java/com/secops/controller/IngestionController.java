package com.secops.controller;

import com.secops.model.MaliciousActivityRecord;
import com.secops.service.IngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class IngestionController {

    private final IngestionService ingestionService;

    @PostMapping("/ingest")
    public ResponseEntity<Map<String, Object>> ingestRecords(
            @RequestBody List<MaliciousActivityRecord> records) {
        
        log.info("Received {} records for ingestion", records.size());
        
        try {
            int processedCount = ingestionService.processRecords(records);
            
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "recordsReceived", records.size(),
                    "recordsProcessed", processedCount
            ));
        } catch (Exception e) {
            log.error("Error during ingestion: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }
}
