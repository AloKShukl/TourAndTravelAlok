package com.files.controller;

import com.files.config.DBConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class BookServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendError(403, "Invalid session.");
            return;
        }

        String token =
            (String) session.getAttribute("CSRF_TOKEN");

        if (token == null ||
            !token.equals(request.getParameter("csrfToken"))) {

            response.sendError(403, "Invalid request.");
            return;
        }

        String destination = request.getParameter("Destination");
        String from = request.getParameter("From");
        String guests = request.getParameter("Guests");
        String phone = request.getParameter("Contact");
        String arrival = request.getParameter("Arrival");
        String leaving = request.getParameter("Leaving");

        if (destination == null ||
            destination.isBlank() ||
            destination.length() > 150 ||
            !destination.matches("[\\p{L}\\p{M}\\p{N} .,()'\\-]+") ||
            from == null || from.isBlank() ||
            from.length() > 150 ||
            !from.matches("[\\p{L}\\p{M}\\p{N} .,()'\\-]+") ||
            guests == null ||
            !guests.matches("[0-9]{1,2}") ||
            phone == null ||
            !phone.matches("[6-9][0-9]{9}") ||
            arrival == null || leaving == null ||
            !arrival.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") ||
            !leaving.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {

            response.sendError(400, "Invalid booking details.");
            return;
        }

        int guestCount = Integer.parseInt(guests);

        if (guestCount < 1 || guestCount > 50) {
            response.sendError(400,
                "Guests must be between 1 and 50.");
            return;
        }

        try {

            LocalDate arrivalDate = LocalDate.parse(arrival);
            LocalDate leavingDate = LocalDate.parse(leaving);

            LocalDate today =
                LocalDate.now(ZoneId.of("Asia/Kolkata"));

            if (arrivalDate.isBefore(today) ||
                leavingDate.isBefore(arrivalDate) ||
                leavingDate.isAfter(today.plusYears(2))) {

                response.sendError(400,
                    "Invalid arrival or departure date.");
                return;
            }

        } catch (DateTimeParseException e) {

            response.sendError(400, "Invalid date format.");
            return;
        }

        synchronized (session) {

            Long lastBooking =
                (Long) session.getAttribute("LAST_BOOKING");

            long now = System.currentTimeMillis();

            if (lastBooking != null &&
                now - lastBooking < 60000) {

                response.sendError(429,
                    "Please wait 60 seconds before booking again.");
                return;
            }

            session.setAttribute("LAST_BOOKING", now);
        }

        String sql = "INSERT INTO Book "
                   + "(Destination, Guests, Phone, Arrival, "
                   + "Leaving, WhereFrom, Booking_Time) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection =
                 DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, destination.trim());
            statement.setInt(2, guestCount);
            statement.setLong(3, Long.parseLong(phone));
            statement.setString(4, arrival);
            statement.setString(5, leaving);
            statement.setString(6, from.trim());
            statement.setString(7,
                LocalDateTime.now(
                    ZoneId.of("Asia/Kolkata")).toString());

            if (statement.executeUpdate() == 1) {

                response.sendRedirect(
                    request.getContextPath() + "/BookSuccess.jsp"
                );

            } else {

                response.sendError(500,
                    "Unable to complete booking.");
            }

        } catch (SQLException e) {

            response.sendError(503,
                "Booking service temporarily unavailable.");
        }
    }
}
