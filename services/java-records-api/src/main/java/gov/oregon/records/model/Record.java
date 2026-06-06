package gov.oregon.records.model;

/**
 * Represents a single public record entry.
 */
public class Record {

    private String id;
    private String caseNumber;
    private String title;
    private String agency;
    private String filedDate;
    private String recordType;
    private String redactionStatus;

    public Record() {
    }

    public Record(String id, String caseNumber, String title, String agency,
                  String filedDate, String recordType, String redactionStatus) {
        this.id = id;
        this.caseNumber = caseNumber;
        this.title = title;
        this.agency = agency;
        this.filedDate = filedDate;
        this.recordType = recordType;
        this.redactionStatus = redactionStatus;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCaseNumber() { return caseNumber; }
    public void setCaseNumber(String caseNumber) { this.caseNumber = caseNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAgency() { return agency; }
    public void setAgency(String agency) { this.agency = agency; }

    public String getFiledDate() { return filedDate; }
    public void setFiledDate(String filedDate) { this.filedDate = filedDate; }

    public String getRecordType() { return recordType; }
    public void setRecordType(String recordType) { this.recordType = recordType; }

    public String getRedactionStatus() { return redactionStatus; }
    public void setRedactionStatus(String redactionStatus) { this.redactionStatus = redactionStatus; }
}
