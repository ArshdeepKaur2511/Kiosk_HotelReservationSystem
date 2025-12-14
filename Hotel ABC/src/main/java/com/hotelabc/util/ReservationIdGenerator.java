package com.hotelabc.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class ReservationIdGenerator {

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final AtomicInteger RES_COUNTER = new AtomicInteger(0);
    private static final AtomicInteger GUEST_COUNTER = new AtomicInteger(0);

    static {
        String today = LocalDate.now().format(DF);
        try {
            int maxGuestSeq = getMaxSequenceForDate("guests", "guest_id", "GUEST-" + today + "-");
            GUEST_COUNTER.set(maxGuestSeq);

            int maxResSeq = getMaxSequenceForDate("reservations", "reservation_id", "RES-" + today + "-");
            RES_COUNTER.set(maxResSeq);
        } catch (SQLException e) {
            e.printStackTrace();
            // Log or handle as needed
        }
    }

    public static String generateReservationId() {
        String date = LocalDate.now().format(DF);
        int n = RES_COUNTER.incrementAndGet();
        return String.format("RES-%s-%04d", date, n);
    }

    public static String generateGuestId() {
        String date = LocalDate.now().format(DF);
        int n = GUEST_COUNTER.incrementAndGet();
        return String.format("GUEST-%s-%04d", date, n);
    }

    private static int getMaxSequenceForDate(String tableName, String columnName, String prefix) throws SQLException {
        int maxSeq = 0;

        // Calculate substring start index for the numeric sequence part
        // The prefix length is length of prefix string (e.g. "GUEST-20250808-" = 15)
        int prefixLength = prefix.length();

        // SQL: Extract substring starting at prefixLength + 1 (1-based)
        // Then cast it to unsigned int to find max
        String sql = String.format(
                "SELECT MAX(CAST(SUBSTRING(%s, ?) AS UNSIGNED)) AS max_seq FROM %s WHERE %s LIKE ?",
                columnName, tableName, columnName);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, prefixLength + 1);
            ps.setString(2, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    maxSeq = rs.getInt("max_seq");
                }
            }
        }

        return maxSeq;
    }
}
