package com.secops;

import com.secops.model.MaliciousActivityRecord;
import com.secops.util.CsvParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MaliciousActivityIngestionApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void testCsvParsing(@TempDir Path tempDir) throws IOException {
        Path csvFile = tempDir.resolve("test.csv");
        String csvContent = """
                id;asset_name;ip;created_utc;source;category
                1;server_test;192.168.1.1;01/01/2024 00:00;test_source;phising
                2;server_prod;10.0.0.1;02/01/2024 00:00;prod_source;exploit
                """;
        
        Files.writeString(csvFile, csvContent);
        
        List<MaliciousActivityRecord> records = CsvParser.parseFile(csvFile.toString(), null);
        
        assertEquals(2, records.size());
        assertEquals(1L, records.get(0).getId());
        assertEquals("server_test", records.get(0).getAssetName());
        assertEquals("192.168.1.1", records.get(0).getIp());
    }

    @Test
    void testCsvParsingWithInvalidRecords(@TempDir Path tempDir) throws IOException {
        Path csvFile = tempDir.resolve("test_invalid.csv");
        String csvContent = """
                id;asset_name;ip;created_utc;source;category
                1;server_test;192.168.1.1;01/01/2024 00:00;test_source;phising
                invalid;;;;;
                3;server_prod;10.0.0.1;03/01/2024 00:00;prod_source;exploit
                """;
        
        Files.writeString(csvFile, csvContent);
        
        List<MaliciousActivityRecord> records = CsvParser.parseFile(csvFile.toString(), null);
        
        assertEquals(2, records.size(), "Should skip invalid records");
    }

    @Test
    void testCsvParsingWithFilter(@TempDir Path tempDir) throws IOException {
        Path csvFile = tempDir.resolve("test_filter.csv");
        String csvContent = """
                id;asset_name;ip;created_utc;source;category
                1;server_test;192.168.1.1;01/01/2024 00:00;pxtrpf;phising
                2;server_prod;10.0.0.1;02/01/2024 00:00;defender;exploit
                3;server_dev;172.16.0.1;03/01/2024 00:00;pxtrpf;malware
                """;
        
        Files.writeString(csvFile, csvContent);
        
        List<MaliciousActivityRecord> records = CsvParser.parseFile(
                csvFile.toString(),
                record -> "pxtrpf".equals(record.getSource())
        );
        
        assertEquals(2, records.size());
        assertTrue(records.stream().allMatch(r -> "pxtrpf".equals(r.getSource())));
    }
}
