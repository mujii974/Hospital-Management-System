package com.hms.dao;

import com.hms.db.DatabaseManager;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class AuditLogDAO {

    // Insert-only — no update or delete methods
    // Throws SQLException so callers can handle failure appropriately
    public void write(String userId, String actionType, String targetRecordId,
                      String oldValue, String newValue) throws SQLException {
        String sql = "INSERT INTO audit_log (user_id, timestamp, action_type, " +
                "target_record_id, old_value, new_value) VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = DatabaseManager.getConnection().prepareStatement(sql);
        ps.setString(1, userId);
        ps.setString(2, LocalDateTime.now().toString());
        ps.setString(3, actionType);
        ps.setString(4, targetRecordId);
        ps.setString(5, oldValue);
        ps.setString(6, newValue);
        ps.executeUpdate();
        ps.close();
    }
}
