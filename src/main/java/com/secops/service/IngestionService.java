package com.secops.service;

import com.secops.constants.AppConstants;
import com.secops.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class IngestionService {

    private final EnrichmentService enrichmentService;
    private final AnalyticsService analyticsService;

    public int processRecords(List<MaliciousActivityRecord> records) {
        log.info("Starting ingestion of {} records", records.size());
        
        int successCount = 0;
        int errorCount = 0;
        
        for (int i = 0; i < records.size(); i++) {
            MaliciousActivityRecord record = records.get(i);
            
            try {
                EnrichmentRequest enrichmentRequest = buildEnrichmentRequest(record);
                EnrichmentResponse enrichmentResponse = enrichmentService.enrich(enrichmentRequest);

                AnalyticsRecord analyticsRecord = buildAnalyticsRecord(record, enrichmentResponse);
                analyticsService.sendRecords(Collections.singletonList(analyticsRecord));
                
                successCount++;
                if ((i + 1) % AppConstants.PROGRESS_LOG_INTERVAL == 0) {
                    log.info("Progress: {}/{} records processed", i + 1, records.size());
                }
                
            } catch (Exception e) {
                errorCount++;
                log.error("Failed to process record {}: {}",
                        record.getId(), e.getCause() != null ? e.getCause().getMessage() : e.getMessage());
                
                try {
                    Thread.sleep(AppConstants.ERROR_BACKOFF_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        log.info("Ingestion complete: {} successful, {} failed out of {} total", 
                successCount, errorCount, records.size());
        return successCount;
    }
    
    private EnrichmentRequest buildEnrichmentRequest(MaliciousActivityRecord record) {
        return EnrichmentRequest.builder()
                .id(record.getId())
                .asset(record.getAssetName())
                .ip(record.getIp())
                .category(CategoryEnum.normalize(record.getCategory()))
                .build();
    }
    
    private AnalyticsRecord buildAnalyticsRecord(MaliciousActivityRecord record, 
                                                   EnrichmentResponse enrichmentResponse) {
        return AnalyticsRecord.builder()
                .id(record.getId())
                .asset(record.getAssetName())
                .ip(record.getIp())
                .category(enrichmentResponse.getCategory())
                .asn(enrichmentResponse.getAsn())
                .correlationId(enrichmentResponse.getCorrelationId())
                .build();
    }
}
