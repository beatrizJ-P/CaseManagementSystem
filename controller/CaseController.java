package controller;

import model.Case;
import repository.CaseRepository;
import java.time.LocalDate;
import java.util.List;

public class CaseController {

    private CaseRepository caseRepository;

    public CaseController() {
        this.caseRepository = new CaseRepository();
    }

    public boolean createCase(String clientName, String caseType,
                               String description, LocalDate hearingDate) {
        if (!validateInput(clientName, caseType)) {
            return false;
        }
        Case newCase = new Case(0, clientName, caseType, description, hearingDate);
        return caseRepository.saveCase(newCase);
    }

    public List<Case> searchCases(String clientName) {
        if (clientName == null || clientName.trim().isEmpty()) {
            return List.of();
        }
        return caseRepository.searchByClientName(clientName.trim());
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