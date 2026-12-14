package com.files.entites;

import com.files.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDataDao {

    public List<BookData> getRecords(int start, int total) {

        List<BookData> records = new ArrayList<>();

        start = Math.max(0, start);
        total = Math.max(1, Math.min(total, 100));

        String sql = "SELECT Destination, Guests, Phone, "
                   + "Arrival, Leaving, WhereFrom, Booking_Time "
                   + "FROM Book ORDER BY Booking_Time DESC "
                   + "LIMIT ?, ?";

        try (Connection connection =
                 DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setInt(1, start);
            statement.setInt(2, total);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    BookData data = new BookData();

                    data.setDestination(rs.getString("Destination"));
                    data.setGuests(rs.getInt("Guests"));
                    data.setPhone(rs.getLong("Phone"));
                    data.setArrival(rs.getString("Arrival"));
                    data.setLeaving(rs.getString("Leaving"));
                    data.setFrom(rs.getString("WhereFrom"));
                    data.setBooking_Time(rs.getString("Booking_Time"));

                    records.add(data);
                }
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Unable to retrieve bookings.", e);
        }

        return records;
    }

    public int countRecords() {

        String sql = "SELECT COUNT(*) FROM Book";

        try (Connection connection =
                 DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Unable to count bookings.", e);
        }

        return 0;
    }
}
