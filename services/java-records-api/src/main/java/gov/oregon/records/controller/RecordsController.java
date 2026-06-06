package gov.oregon.records.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import gov.oregon.records.model.Record;
import gov.oregon.records.service.RecordsService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST controller for the Oregon Public Records lookup API.
 *
 * NOTE (demo): user-supplied input is passed to the log4j logger and to
 * jackson deserialization to exercise the pinned vulnerable libraries so
 * IBM Concert can rank exploitability. INTENTIONAL — DEMO ONLY.
 */
@RestController
@RequestMapping("/api/records")
public class RecordsController {

    private static final Logger log = LogManager.getLogger(RecordsController.class);

    private final RecordsService recordsService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RecordsController(RecordsService recordsService) {
        this.recordsService = recordsService;
    }

    @GetMapping("/search")
    public ResponseEntity<List<Record>> search(@RequestParam(name = "q", required = false) String query) {
        // log4j-core 2.14.1 — logging user-controllable input (CVE-2021-44228 surface)
        log.info("Public records search requested for query: {}", query);
        return ResponseEntity.ok(recordsService.searchRecords(query));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable String id) {
        log.info("Public records lookup by id: {}", id);
        Optional<Record> record = recordsService.findById(id);
        if (record.isPresent()) {
            return ResponseEntity.ok(record.get());
        }
        Map<String, String> body = new HashMap<>();
        body.put("error", "Record not found");
        body.put("id", id);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody String rawJson) {
        try {
            // jackson-databind 2.12.0 deserialization (CVE-2020-36518 surface)
            JsonNode node = objectMapper.readTree(rawJson);
            Record record = objectMapper.treeToValue(node, Record.class);
            Record saved = recordsService.addRecord(record);
            log.info("New public record submitted: {}", saved.getTitle());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            log.warn("Failed to parse submitted record payload: {}", e.getMessage());
            Map<String, String> body = new HashMap<>();
            body.put("error", "Invalid record payload");
            return ResponseEntity.badRequest().body(body);
        }
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "java-records-api");
        status.put("recordCount", recordsService.count());
        return status;
    }
}
