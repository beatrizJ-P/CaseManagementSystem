package model;

import java.time.LocalDate;

public class Case {
    private int caseId;
    private String clientName;
    private String caseType;
    private String description;
    private LocalDate hearingDate;
    private String status;

    public Case(int caseId, String clientName, String caseType,
                String description, LocalDate hearingDate, String status) {
        this.caseId = caseId;
        this.clientName = clientName;
        this.caseType = caseType;
        this.description = description;
        this.hearingDate = hearingDate;
        this.status = status != null ? status : "Active";
    }

    public int getCaseId() { return caseId; }
    public String getClientName() { return clientName; }
    public String getCaseType() { return caseType; }
    public String getDescription() { return description; }
    public LocalDate getHearingDate() { return hearingDate; }
    public String getStatus() { return status; }

    public void setClientName(String clientName) { this.clientName = clientName; }
    public void setCaseType(String caseType) { this.caseType = caseType; }
    public void setDescription(String description) { this.description = description; }
    public void setHearingDate(LocalDate hearingDate) { this.hearingDate = hearingDate; }
    public void setStatus(String status) { this.status = status; }
}