package com.secops.constants;

public final class AppConstants {

    private AppConstants() {
    }

    // HTTP Headers
    public static final String HEADER_AUTHORIZATION = "Authorization";
    
    // CSV Column Names
    public static final String CSV_COL_ID = "id";
    public static final String CSV_COL_ASSET_NAME = "asset_name";
    public static final String CSV_COL_IP = "ip";
    public static final String CSV_COL_CREATED_UTC = "created_utc";
    public static final String CSV_COL_SOURCE = "source";
    public static final String CSV_COL_CATEGORY = "category";
    
    // Processing
    public static final int ERROR_BACKOFF_MS = 2000;
    public static final int PROGRESS_LOG_INTERVAL = 50;
}
