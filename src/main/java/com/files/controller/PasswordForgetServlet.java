package com.files.controller;

import com.files.entites.Datadao;
import com.files.service.EmailService;
import com.files.service.OtpService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class PasswordForgetServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");
        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String pass = request.getParameter("pass");
        String pass1 = request.getParameter("pass1");

        if (email == null || email.length() > 150
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || pass == null || pass.length() < 8
                || pass.getBytes(StandardCharsets.UTF_8).length > 72
                || pass.indexOf('\0') >= 0
                || !pass.equals(pass1)) {

            response.sendError(400,
                "Invalid email or password details.");
            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        HttpSession session = request.getSession(true);

        synchronized (session) {

            Long lastSent = (Long) session.getAttribute(
                "RESET_LAST_SENT");

            long now = System.currentTimeMillis();

            if (lastSent != null && now - lastSent < 60000) {
                response.sendError(429,
                    "Please wait 60 seconds before trying again.");
                return;
            }

            session.setAttribute("RESET_LAST_SENT", now);

            OtpService.clearOtp(session, "RESET");

            session.removeAttribute("RESET_EMAIL");
            session.removeAttribute("RESET_PASSWORD");
            session.removeAttribute("RESET_EXPIRY");

            if (new Datadao().searchUser(email) != null) {

                String otp = OtpService.generateOtp(
                    session, "RESET", email);

                try {

                    EmailService.sendEmail(
                        email,
                        "Tour and Travel - Password Reset OTP",
                        "Your password reset OTP is: " + otp
                        + "\nThis OTP is valid for 5 minutes."
                        + "\nDo not share this OTP with anyone."
                    );

                    session.setAttribute("RESET_EMAIL", email);
                    session.setAttribute("RESET_PASSWORD", pass);
                    session.setAttribute(
                        "RESET_EXPIRY", now + 300000L);

                } catch (IOException e) {

                    OtpService.clearOtp(session, "RESET");

                    response.sendError(503,
                        "Unable to process request. Try again later.");
                    return;
                }
            }
        }

        request.getRequestDispatcher("/OTPverifyReset.jsp")
               .forward(request, response);
    }
}
