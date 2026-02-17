package com.secops.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsRecord {
    private Long id;
    private String asset;
    private String ip;
    private String category;
    private String asn;
    private Long correlationId;
}
