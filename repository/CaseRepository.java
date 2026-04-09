package repository;

import model.Case;
import model.Note;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CaseRepository {

    private static final String DB_URL = "jdbc:sqlite:" +
        System.getProperty("user.dir") + "/casemanagement.db";

    public CaseRepository() {
        createTableIfNotExists();
        addStatusColumnIfMissing();
        createNotesTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS cases (
                caseId      INTEGER PRIMARY KEY AUTOINCREMENT,
                clientName  TEXT NOT NULL,
                caseType    TEXT NOT NULL,
                description TEXT,
                hearingDate TEXT,
                status      TEXT DEFAULT 'Active'
            )
            """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Error creating table: " + e.getMessage());
        }
    }

    private void addStatusColumnIfMissing() {
        String sql = "ALTER TABLE cases ADD COLUMN status TEXT DEFAULT 'Active'";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            // Column already exists — safe to ignore
        }
    }

    private void createNotesTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS notes (
                noteId      INTEGER PRIMARY KEY AUTOINCREMENT,
                caseId      INTEGER NOT NULL,
                content     TEXT NOT NULL,
                timestamp   TEXT NOT NULL,
                FOREIGN KEY (caseId) REFERENCES cases(caseId)
            )
            """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Error creating notes table: " + e.getMessage());
        }
    }

    public int saveCase(Case c) {
        String sql = """
            INSERT INTO cases (clientName, caseType, description, hearingDate, status)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql,
                 Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, c.getClientName());
            pstmt.setString(2, c.getCaseType());
            pstmt.setString(3, c.getDescription());
            pstmt.setString(4, c.getHearingDate() != null ?
                              c.getHearingDate().toString() : null);
            pstmt.setString(5, c.getStatus() != null ? c.getStatus() : "Active");
            pstmt.executeUpdate();
            ResultSet keys = pstmt.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Error saving case: " + e.getMessage());
        }
        return -1;
    }

    public Case fetchCaseById(int caseId) {
        String sql = "SELECT * FROM cases WHERE caseId = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, caseId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String dateStr = rs.getString("hearingDate");
                LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : null;
                return new Case(
                    rs.getInt("caseId"),
                    rs.getString("clientName"),
                    rs.getString("caseType"),
                    rs.getString("description"),
                    date,
                    rs.getString("status")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error fetching case: " + e.getMessage());
        }
        return null;
    }

    public boolean updateCase(Case c) {
        String sql = """
            UPDATE cases
            SET clientName = ?, caseType = ?, description = ?, hearingDate = ?, status = ?
            WHERE caseId = ?
            """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getClientName());
            pstmt.setString(2, c.getCaseType());
            pstmt.setString(3, c.getDescription());
            pstmt.setString(4, c.getHearingDate() != null ?
                              c.getHearingDate().toString() : null);
            pstmt.setString(5, c.getStatus() != null ? c.getStatus() : "Active");
            pstmt.setInt(6, c.getCaseId());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error updating case: " + e.getMessage());
            return false;
        }
    }

    public boolean resolveCase(int caseId, String resolutionSummary) {
        String sql = """
            UPDATE cases
            SET status = 'Resolved', description = ?
            WHERE caseId = ?
            """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, resolutionSummary);
            pstmt.setInt(2, caseId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error resolving case: " + e.getMessage());
            return false;
        }
    }

    public boolean archiveCase(int caseId, String reason) {
        String sql = """
            UPDATE cases
            SET status = 'Archived', description = ?
            WHERE caseId = ?
            """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, reason);
            pstmt.setInt(2, caseId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error archiving case: " + e.getMessage());
            return false;
        }
    }

    public boolean saveNote(Note note) {
        String sql = """
            INSERT INTO notes (caseId, content, timestamp)
            VALUES (?, ?, ?)
            """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, note.getCaseId());
            pstmt.setString(2, note.getContent());
            pstmt.setString(3, note.getTimestamp().toString());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error saving note: " + e.getMessage());
            return false;
        }
    }

    public List<Note> fetchNotesByCaseId(int caseId) {
        String sql = "SELECT * FROM notes WHERE caseId = ? ORDER BY timestamp ASC";
        List<Note> results = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, caseId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                results.add(new Note(
                    rs.getInt("noteId"),
                    rs.getInt("caseId"),
                    rs.getString("content"),
                    LocalDateTime.parse(rs.getString("timestamp"))
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching notes: " + e.getMessage());
        }
        return results;
    }

    public List<Case> searchByClientName(String name) {
        String sql = "SELECT * FROM cases WHERE clientName LIKE ? AND status != 'Archived'";
        List<Case> results = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + name + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String dateStr = rs.getString("hearingDate");
                LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : null;
                results.add(new Case(
                    rs.getInt("caseId"),
                    rs.getString("clientName"),
                    rs.getString("caseType"),
                    rs.getString("description"),
                    date,
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error searching: " + e.getMessage());
        }
        return results;
    }

    public List<Case> fetchAllCases() {
        String sql = "SELECT * FROM cases WHERE status != 'Archived' ORDER BY hearingDate ASC";
        List<Case> results = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String dateStr = rs.getString("hearingDate");
                LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : null;
                results.add(new Case(
                    rs.getInt("caseId"),
                    rs.getString("clientName"),
                    rs.getString("caseType"),
                    rs.getString("description"),
                    date,
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching all cases: " + e.getMessage());
        }
        return results;
    }
}