package com.secops.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaliciousActivityRecord {
    private Long id;
    private String assetName;
    private String ip;
    private String createdUtc;
    private String source;
    private String category;
}
