package model;

import repository.CaseRepository;
import java.time.LocalDate;
import java.util.List;

public class CaseController {

    private CaseRepository caseRepository;

    public CaseController() {
        this.caseRepository = new CaseRepository();
    }

    public int createCase(String clientName, String caseType,
                          String description, LocalDate hearingDate) {
        if (!validateInput(clientName, caseType)) {
            return -1;
        }
        Case newCase = new Case(0, clientName, caseType, description, hearingDate, "Active");
        return caseRepository.saveCase(newCase);
    }

    public List<Case> searchCases(String clientName) {
        if (clientName == null || clientName.trim().isEmpty()) {
            return List.of();
        }
        return caseRepository.searchByClientName(clientName.trim());
    }

    public Case getCaseDetails(int caseId) {
        return caseRepository.fetchCaseById(caseId);
    }

    public boolean editCase(int caseId, String clientName, String caseType,
                             String description, LocalDate hearingDate) {
        if (!validateInput(clientName, caseType)) {
            return false;
        }
        Case existing = caseRepository.fetchCaseById(caseId);
        String status = existing != null ? existing.getStatus() : "Active";
        Case updatedCase = new Case(caseId, clientName, caseType,
                                    description, hearingDate, status);
        return caseRepository.updateCase(updatedCase);
    }

    public boolean resolveCase(int caseId, String resolutionSummary) {
        if (resolutionSummary == null || resolutionSummary.trim().isEmpty()) {
            return false;
        }
        return caseRepository.resolveCase(caseId, resolutionSummary.trim());
    }

    public List<Case> getAllCases() {
        return caseRepository.fetchAllCases();
    }

    private boolean validateInput(String clientName, String caseType) {
        if (clientName == null || clientName.trim().isEmpty()) {
            return false;
        }
        if (caseType == null || caseType.trim().isEmpty()) {
            return false;
        }
        return true;
    }
}