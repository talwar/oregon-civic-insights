package gov.oregon.records.service;

import gov.oregon.records.model.Record;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Mock data service backing the Public Records API.
 * Returns realistic-looking public records — no real PII.
 */
@Service
public class RecordsService {

    private final List<Record> records = new ArrayList<>();
    private final AtomicInteger sequence = new AtomicInteger(1000);

    public RecordsService() {
        seed();
    }

    private void seed() {
        records.add(new Record("1001", "OR-2024-001847", "Land Use Variance Application — Bend",
                "Department of Land Conservation", "2024-03-12", "PERMIT", "PUBLIC"));
        records.add(new Record("1002", "OR-2024-002310", "Public Works Contract Award — Salem Bridge",
                "Oregon Department of Transportation", "2024-04-02", "CONTRACT", "PARTIALLY_REDACTED"));
        records.add(new Record("1003", "OR-2024-002998", "Environmental Impact Filing — Willamette",
                "Department of Environmental Quality", "2024-05-18", "FILING", "PUBLIC"));
        records.add(new Record("1004", "OR-2024-003521", "Business License Renewal — Portland Metro",
                "Secretary of State", "2024-06-01", "LICENSE", "PUBLIC"));
        records.add(new Record("1005", "OR-2023-009114", "Property Tax Appeal Determination",
                "Department of Revenue", "2023-11-27", "DETERMINATION", "REDACTED"));
    }

    public List<Record> searchRecords(String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>(records);
        }
        String q = query.toLowerCase();
        return records.stream()
                .filter(r -> r.getTitle().toLowerCase().contains(q)
                        || r.getAgency().toLowerCase().contains(q)
                        || r.getCaseNumber().toLowerCase().contains(q)
                        || r.getRecordType().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public Optional<Record> findById(String id) {
        return records.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public Record addRecord(Record record) {
        if (record.getId() == null || record.getId().isEmpty()) {
            record.setId(String.valueOf(sequence.incrementAndGet()));
        }
        records.add(record);
        return record;
    }

    public int count() {
        return records.size();
    }
}
