package com.files.controller;

import com.files.service.EmailService;
import java.io.IOException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class MailServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("CSRF_TOKEN") == null ||
            !session.getAttribute("CSRF_TOKEN")
                .equals(request.getParameter("csrfToken"))) {

            response.sendError(403, "Invalid request.");
            return;
        }

        String name = request.getParameter("name");
        String email = request.getParameter("to");
        String phone = request.getParameter("phone");
        String subject = request.getParameter("sub");
        String message = request.getParameter("message");

        if (name == null || name.isBlank() ||
            name.length() > 100 ||
            email == null || email.length() > 150 ||
            !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") ||
            phone == null || !phone.matches("[0-9]{10}") ||
            subject == null || subject.isBlank() ||
            subject.length() > 150 ||
            message == null || message.isBlank() ||
            message.length() > 3000) {

            response.sendError(400, "Invalid contact details.");
            return;
        }

        String ownerEmail = System.getenv("CONTACT_EMAIL");

        if (ownerEmail == null || ownerEmail.isBlank()) {
            ownerEmail = System.getenv("BREVO_SENDER_EMAIL");
        }

        if (ownerEmail == null || ownerEmail.isBlank()) {
            response.sendError(503, "Email service unavailable.");
            return;
        }

        synchronized (session) {

            Long lastSent =
                (Long) session.getAttribute("CONTACT_LAST_SENT");

            long now = System.currentTimeMillis();

            if (lastSent != null && now - lastSent < 60000) {
                response.sendError(429,
                    "Please wait 60 seconds before sending again.");
                return;
            }

            session.setAttribute("CONTACT_LAST_SENT", now);
        }

        String body =
            "Name: " + name +
            "\nEmail: " + email +
            "\nPhone: " + phone +
            "\nSubject: " + subject +
            "\n\nMessage:\n" + message;

        try {
            EmailService.sendEmail(
                ownerEmail,
                "Tour and Travel - Contact Enquiry",
                body
            );

            response.setContentType("text/html;charset=UTF-8");

            response.getWriter().println(
                "<h2>Message submitted successfully!</h2>" +
                "<a href='Index.jsp'>Back to Home</a>"
            );

        } catch (IOException e) {
            response.sendError(503,
                "Unable to send message. Please try again later.");
        }
    }
}
