package com.files.controller;

import com.files.config.DBConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ProfileImageServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.setHeader("Cache-Control", "no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("AUTH_EMAIL") == null ||
            !"USER".equals(session.getAttribute("AUTH_ROLE"))) {

            response.sendError(403);
            return;
        }

        String email =
            (String) session.getAttribute("AUTH_EMAIL");

        String sql = "SELECT profile_image FROM Tourdata "
                   + "WHERE Email=? AND role='USER'";

        try (Connection connection =
                 DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    byte[] image =
                        result.getBytes("profile_image");

                    if (image != null && image.length > 0) {

                        response.setContentType("image/jpeg");
                        response.setContentLength(image.length);
                        response.getOutputStream().write(image);
                        return;
                    }
                }
            }

            response.sendRedirect(
                request.getContextPath() +
                "/Images/default-avatar.svg"
            );

        } catch (SQLException e) {

            response.sendError(503);
        }
    }
}
