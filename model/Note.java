package model;

import java.time.LocalDateTime;

public class Note {
    private int noteId;
    private int caseId;
    private String content;
    private LocalDateTime timestamp;

    public Note(int noteId, int caseId, String content, LocalDateTime timestamp) {
        this.noteId = noteId;
        this.caseId = caseId;
        this.content = content;
        this.timestamp = timestamp;
    }

    public int getNoteId() { return noteId; }
    public int getCaseId() { return caseId; }
    public String getContent() { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public void setContent(String content) { this.content = content; }
}