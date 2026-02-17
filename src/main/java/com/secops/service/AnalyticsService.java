package com.secops.service;

import com.secops.constants.AppConstants;
import com.secops.model.AnalyticsRecord;
import com.secops.model.AnalyticsResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Slf4j
@Service
public class AnalyticsService {

    private final WebClient webClient;
    private final String authHeader;
    private final RateLimiter rateLimiter;

    public AnalyticsService(
            @Value("${analytics.service.url}") String analyticsUrl,
            @Value("${services.auth.header}") String authHeader,
            RateLimiter rateLimiter) {
        this.authHeader = authHeader;
        this.rateLimiter = rateLimiter;
        this.webClient = WebClient.builder()
                .baseUrl(analyticsUrl)
                .build();
    }

    public AnalyticsResponse sendRecords(List<AnalyticsRecord> records) throws InterruptedException {
        rateLimiter.acquire();
        
        try {
            return webClient.post()
                    .header(AppConstants.HEADER_AUTHORIZATION, authHeader)
                    .bodyValue(records)
                    .retrieve()
                    .bodyToMono(AnalyticsResponse.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Failed to send records to Analytics Service", e);
        }
    }
}

