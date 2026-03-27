package repository;

import model.Case;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CaseRepository {

    private static final String DB_URL = "jdbc:sqlite:casemanagement.db";

    public CaseRepository() {
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS cases (
                caseId      INTEGER PRIMARY KEY AUTOINCREMENT,
                clientName  TEXT NOT NULL,
                caseType    TEXT NOT NULL,
                description TEXT,
                hearingDate TEXT
            )
            """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Error creating table: " + e.getMessage());
        }
    }

    public boolean saveCase(Case c) {
        String sql = """
            INSERT INTO cases (clientName, caseType, description, hearingDate)
            VALUES (?, ?, ?, ?)
            """;
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getClientName());
            pstmt.setString(2, c.getCaseType());
            pstmt.setString(3, c.getDescription());
            pstmt.setString(4, c.getHearingDate() != null ?
                              c.getHearingDate().toString() : null);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error saving case: " + e.getMessage());
            return false;
        }
    }

    public List<Case> searchByClientName(String name) {
        String sql = "SELECT * FROM cases WHERE clientName LIKE ?";
        List<Case> results = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + name + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String dateStr = rs.getString("hearingDate");
                LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : null;
                Case c = new Case(
                    rs.getInt("caseId"),
                    rs.getString("clientName"),
                    rs.getString("caseType"),
                    rs.getString("description"),
                    date
                );
                results.add(c);
            }
        } catch (SQLException e) {
            System.out.println("Error searching: " + e.getMessage());
        }
        return results;
    }
}
