package com.secops.service;

import com.secops.constants.AppConstants;
import com.secops.model.EnrichmentRequest;
import com.secops.model.EnrichmentResponse;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Service
public class EnrichmentService {

    private final WebClient webClient;
    private final String authHeader;

    public EnrichmentService(
            @Value("${enrichment.service.url}") String enrichmentUrl,
            @Value("${services.auth.header}") String authHeader) {
        this.authHeader = authHeader;
        this.webClient = WebClient.builder()
                .baseUrl(enrichmentUrl)
                .build();
    }

    @Retry(name = "enrichment", fallbackMethod = "enrichFallback")
    public EnrichmentResponse enrich(EnrichmentRequest request) {
        try {
            return webClient.post()
                    .header(AppConstants.HEADER_AUTHORIZATION, authHeader)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(EnrichmentResponse.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Enrichment failed for record " + request.getId(), e);
        }
    }

    private EnrichmentResponse enrichFallback(EnrichmentRequest request, Exception e) {
        log.warn("Using fallback enrichment for record {}", request.getId());
        return EnrichmentResponse.builder()
                .asn("UNKNOWN")
                .category(request.getCategory())
                .correlationId(request.getId())
                .build();
    }
}

