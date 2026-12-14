package com.files.controller;

import com.files.service.EmailService;
import java.io.IOException;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class SendMailServlet extends HttpServlet {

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
            session.getAttribute("AUTH_EMAIL") == null ||
            !"ADMIN".equals(session.getAttribute("AUTH_ROLE"))) {

            response.sendError(403, "Admin access required.");
            return;
        }

        String token =
            (String) session.getAttribute("CSRF_TOKEN");

        if (token == null ||
            !token.equals(request.getParameter("csrfToken"))) {

            response.sendError(403, "Invalid CSRF token.");
            return;
        }

        String to = request.getParameter("to");
        String subject = request.getParameter("subject");
        String message = request.getParameter("message");

        if (to == null || to.length() > 150 ||
            !to.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") ||
            subject == null || subject.isBlank() ||
            subject.length() > 150 ||
            message == null || message.isBlank() ||
            message.length() > 5000) {

            response.sendError(400, "Invalid email details.");
            return;
        }

        synchronized (session) {

            Long lastSent =
                (Long) session.getAttribute("ADMIN_MAIL_LAST_SENT");

            long now = System.currentTimeMillis();

            if (lastSent != null && now - lastSent < 30000) {
                response.sendError(429,
                    "Please wait 30 seconds before sending again.");
                return;
            }

            session.setAttribute("ADMIN_MAIL_LAST_SENT", now);
        }

        try {

            EmailService.sendEmail(to, subject, message);

            response.setContentType("text/html;charset=UTF-8");

            response.getWriter().println(
                "<h2>Email submitted successfully!</h2>" +
                "<a href='AdminProfile.jsp?Page=1'>Back to Dashboard</a>"
            );

        } catch (IOException e) {

            response.sendError(503,
                "Unable to send email. Please try again later.");
        }
    }
}
