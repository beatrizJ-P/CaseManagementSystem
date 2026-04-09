package model;

import repository.CaseRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

    public boolean archiveCase(int caseId, String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            return false;
        }
        Case existing = caseRepository.fetchCaseById(caseId);
        if (existing == null || !"Resolved".equals(existing.getStatus())) {
            return false;
        }
        return caseRepository.archiveCase(caseId, reason.trim());
    }

    public boolean addNoteToCase(int caseId, String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        Note note = new Note(0, caseId, content.trim(), LocalDateTime.now());
        return caseRepository.saveNote(note);
    }

    public List<Note> getNotesChronologically(int caseId) {
        return caseRepository.fetchNotesByCaseId(caseId);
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

    public List<Case> getUpcomingHearings() {
    List<Case> all = caseRepository.fetchAllCases();
    List<Case> upcoming = new java.util.ArrayList<>();
    LocalDate today = LocalDate.now();
    LocalDate sevenDaysLater = today.plusDays(7);
    for (Case c : all) {
        if ("Active".equals(c.getStatus()) && c.getHearingDate() != null) {
            if (!c.getHearingDate().isBefore(today) &&
                !c.getHearingDate().isAfter(sevenDaysLater)) {
                upcoming.add(c);
            }
        }
    }
    return upcoming;
}
}