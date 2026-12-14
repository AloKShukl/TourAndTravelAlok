package com.files.controller;

import com.files.config.DBConnection;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

@MultipartConfig(
    maxFileSize = 2097152,
    maxRequestSize = 3145728
)
public class ProfileUpdateServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("AUTH_EMAIL") == null ||
            !"USER".equals(session.getAttribute("AUTH_ROLE"))) {

            response.sendError(403, "Login required.");
            return;
        }

        String email =
            (String) session.getAttribute("AUTH_EMAIL");

        String token =
            (String) session.getAttribute("CSRF_TOKEN");

        Part file;

        try {

            if (token == null ||
                !token.equals(request.getParameter("csrfToken"))) {

                response.sendError(403, "Invalid request.");
                return;
            }

            file = request.getPart("image");

        } catch (IllegalStateException e) {

            response.sendError(413, "Maximum image size is 2 MB.");
            return;
        }

        if (file == null || file.getSize() == 0 ||
            file.getSize() > 2097152) {

            response.sendError(400, "Select an image below 2 MB.");
            return;
        }

        synchronized (session) {

            Long lastUpload =
                (Long) session.getAttribute("PROFILE_LAST_UPLOAD");

            long now = System.currentTimeMillis();

            if (lastUpload != null &&
                now - lastUpload < 30000) {

                response.sendError(429,
                    "Please wait 30 seconds before uploading again.");
                return;
            }

            session.setAttribute("PROFILE_LAST_UPLOAD", now);
        }

        BufferedImage original;

        try (InputStream input = file.getInputStream();
             ImageInputStream imageInput =
                 ImageIO.createImageInputStream(input)) {

            if (imageInput == null) {
                response.sendError(400, "Invalid image.");
                return;
            }

            Iterator<ImageReader> readers =
                ImageIO.getImageReaders(imageInput);

            if (!readers.hasNext()) {
                response.sendError(400, "Invalid image.");
                return;
            }

            ImageReader reader = readers.next();

            try {

                String format = reader.getFormatName();

                if (!"JPEG".equalsIgnoreCase(format) &&
                    !"PNG".equalsIgnoreCase(format)) {

                    response.sendError(400,
                        "Only JPEG and PNG images are allowed.");
                    return;
                }

                reader.setInput(imageInput, true, true);

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width <= 0 || height <= 0 ||
                    width > 4000 || height > 4000 ||
                    (long) width * height > 8000000L) {

                    response.sendError(400,
                        "Image dimensions are too large.");
                    return;
                }

                original = reader.read(0);

            } finally {
                reader.dispose();
            }

        } catch (IOException e) {

            response.sendError(400, "Unable to read image.");
            return;
        }

        if (original == null) {
            response.sendError(400, "Invalid image.");
            return;
        }

        double scale = Math.min(
            1.0,
            512.0 / Math.max(
                original.getWidth(), original.getHeight())
        );

        int width = Math.max(1,
            (int) (original.getWidth() * scale));

        int height = Math.max(1,
            (int) (original.getHeight() * scale));

        BufferedImage resized = new BufferedImage(
            width, height, BufferedImage.TYPE_INT_RGB
        );

        Graphics2D graphics = resized.createGraphics();

        try {
            graphics.setColor(java.awt.Color.WHITE);
            graphics.fillRect(0, 0, width, height);
            graphics.drawImage(original, 0, 0,
                width, height, null);
        } finally {
            graphics.dispose();
            original.flush();
        }

        ByteArrayOutputStream output =
            new ByteArrayOutputStream();

        if (!ImageIO.write(resized, "jpg", output)) {
            response.sendError(500, "Image conversion failed.");
            return;
        }

        byte[] imageData = output.toByteArray();

        resized.flush();

        String sql = "UPDATE Tourdata SET profile_image=? "
                   + "WHERE Email=? AND role='USER'";

        try (Connection connection =
                 DBConnection.getConnection();
             PreparedStatement statement =
                 connection.prepareStatement(sql)) {

            statement.setBytes(1, imageData);
            statement.setString(2, email);

            int status = statement.executeUpdate();

            if (status == 1) {

                response.sendRedirect(
                    request.getContextPath() + "/Profile.jsp"
                );

            } else {

                response.sendError(400,
                    "Unable to update profile.");
            }

        } catch (SQLException e) {

            response.sendError(503,
                "Database temporarily unavailable.");
        }
    }
}
