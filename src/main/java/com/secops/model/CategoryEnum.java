package com.secops.model;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum CategoryEnum {
    CONTENT_INJECTION("contentinjection"),
    DRIVE_BY_COMPROMISE("drivebycompromise"),
    EXPLOIT_PUBLIC_FACING("exploitpublicfacingapplication"),
    EXTERNAL_REMOTE_SERVICES("externalremoteservices"),
    HARDWARE_ADDITIONS("hardwareadditions"),
    PHISHING("phishing"),
    REPLICATION_THROUGH_REMOVABLE_MEDIA("replicationthroughremovablemedia"),
    SUPPLY_CHAIN_COMPROMISE("supplychaincompromise"),
    TRUSTED_RELATIONSHIP("trustedrelationship"),
    VALID_ACCOUNTS("validaccounts");

    private final String value;

    CategoryEnum(String value) {
        this.value = value;
    }

    public static String normalize(String category) {
        if (category == null) {
            return null;
        }
        
        String normalized = category.toLowerCase()
                .replaceAll("[^a-z]", "")
                .trim();
        
        return Arrays.stream(values())
                .filter(e -> e.getValue().equals(normalized))
                .findFirst()
                .map(CategoryEnum::getValue)
                .orElse(normalized);
    }
}
