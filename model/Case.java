package model;
import java.time.LocalDate;

public class Case {
    private int caseId;
    private String clientName;
    private String caseType;
    private String description;
    private LocalDate hearingDate;

    public Case(int caseId, String clientName, String caseType, String description, LocalDate hearingDate) {
        this.caseId = caseId;
        this.clientName = clientName;
        this.caseType = caseType;
        this.description = description;
        this.hearingDate = hearingDate;
    }
    
    public int getCaseId() { return caseId; }
    public String getClientName() { return clientName; }
    public String getCaseType() { return caseType; }
    public String getDescription() { return description; }
    public LocalDate getHearingDate() { return hearingDate; }

    public void setClientName(String clientName) { this.clientName = clientName; }
    public void setCaseType(String caseType) { this.caseType = caseType; }
    public void setDescription(String description) { this.description = description; }
    public void setHearingDate(LocalDate hearingDate) { this.hearingDate = hearingDate; }
}
