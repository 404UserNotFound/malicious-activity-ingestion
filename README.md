# Malicious Activity Ingestion System

A Spring Boot 3.2.0 application for ingesting malicious activity logs with CLI and API interfaces.

## Prerequisites

- Java 17+
- Maven 3.6+

## Quick Start

### 1. Build

```bash
mvn clean package
```

### 2. Run as API Server

```bash
java -jar target/malicious-activity-ingestion-1.0.0.jar --server
```

The API starts on `http://localhost:8080`

Health check: `http://localhost:8080/actuator/health`

### 3. Run as CLI

```bash
# Basic usage
java -jar target/malicious-activity-ingestion-1.0.0.jar sample-data.csv

# With filters
java -jar target/malicious-activity-ingestion-1.0.0.jar sample-data.csv --source pxtrpf
java -jar target/malicious-activity-ingestion-1.0.0.jar sample-data.csv --category phising
java -jar target/malicious-activity-ingestion-1.0.0.jar sample-data.csv --asset server
```

## CLI Options

```
  -s, --source           Filter by source
  -c, --category         Filter by category
  -a, --asset            Filter by asset name
```

### GET /actuator/health

Health check endpoint.

## Testing

```bash
# Run tests
mvn test
```

## Troubleshooting

### Issue: Connection refused
**Cause:** API server not running  
**Fix:** Start server with `--server` flag

### Issue: File not found
**Cause:** Invalid file path  
**Fix:** Use absolute path or verify working directory

### Issue: CSV parsing errors
**Cause:** Unexpected delimiter or format  
**Fix:** Ensure CSV has headers and uses semicolon, comma, or tab delimiter