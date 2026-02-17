package com.secops.util;

import com.secops.constants.AppConstants;
import com.secops.model.MaliciousActivityRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Slf4j
public class CsvParser {

    public static List<MaliciousActivityRecord> parseFile(String filePath, Predicate<MaliciousActivityRecord> filter) 
            throws IOException {
        
        List<MaliciousActivityRecord> records = new ArrayList<>();
        char delimiter = detectDelimiter(filePath);
        
        log.info("Parsing CSV file: {} (delimiter: '{}')", filePath, delimiter);
        
        try (Reader reader = new FileReader(filePath);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT
                     .builder()
                     .setDelimiter(delimiter)
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setTrim(true)
                     .build())) {
            
            int skippedCount = 0;
            
            for (CSVRecord csvRecord : csvParser) {
                try {
                    MaliciousActivityRecord record = parseRecord(csvRecord);
                    
                    if (isValid(record)) {
                        if (filter == null || filter.test(record)) {
                            records.add(record);
                        }
                    } else {
                        skippedCount++;
                        log.warn("Skipping invalid record at line {}: missing required fields", 
                                csvRecord.getRecordNumber());
                    }
                } catch (Exception e) {
                    skippedCount++;
                    log.warn("Skipping malformed record at line {}: {}", 
                            csvRecord.getRecordNumber(), e.getMessage());
                }
            }
            
            log.info("Successfully parsed {} records ({} skipped)", records.size(), skippedCount);
        }
        
        return records;
    }
    
    private static MaliciousActivityRecord parseRecord(CSVRecord csvRecord) {
        return MaliciousActivityRecord.builder()
                .id(Long.parseLong(csvRecord.get(AppConstants.CSV_COL_ID)))
                .assetName(csvRecord.get(AppConstants.CSV_COL_ASSET_NAME))
                .ip(csvRecord.get(AppConstants.CSV_COL_IP))
                .createdUtc(csvRecord.get(AppConstants.CSV_COL_CREATED_UTC))
                .source(csvRecord.get(AppConstants.CSV_COL_SOURCE))
                .category(csvRecord.get(AppConstants.CSV_COL_CATEGORY))
                .build();
    }
    
    private static boolean isValid(MaliciousActivityRecord record) {
        return record.getId() != null 
                && isNotBlank(record.getAssetName())
                && isNotBlank(record.getIp())
                && isNotBlank(record.getCategory());
    }
    
    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    private static char detectDelimiter(String filePath) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String firstLine = reader.readLine();
            if (firstLine == null) {
                return ',';
            }
            
            int commas = countOccurrences(firstLine, ',');
            int semicolons = countOccurrences(firstLine, ';');
            int tabs = countOccurrences(firstLine, '\t');
            
            if (semicolons > commas && semicolons > tabs) {
                return ';';
            } else if (tabs > commas && tabs > semicolons) {
                return '\t';
            } else {
                return ',';
            }
        }
    }
    
    private static int countOccurrences(String str, char ch) {
        return str.length() - str.replace(String.valueOf(ch), "").length();
    }
}
