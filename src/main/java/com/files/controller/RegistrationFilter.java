package com.files.controller;

import com.files.entites.Data;
import com.files.service.EmailService;
import com.files.service.OtpService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class RegistrationFilter extends HttpFilter {

    @Override
    protected void doFilter(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        response.setHeader("Cache-Control", "no-store");

        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            response.sendRedirect(
                request.getContextPath() + "/Register.jsp");
            return;
        }

        request.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");
        String pass = request.getParameter("pass");
        String pass1 = request.getParameter("pass1");

        if (name == null || name.isBlank()
                || name.length() > 100
                || email == null || email.length() > 150
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || phone == null
                || !phone.matches("[0-9]{10}")
                || address == null || address.isBlank()
                || address.length() > 255
                || pass == null || pass.length() < 8
                || pass.getBytes(StandardCharsets.UTF_8).length > 72
                || pass.indexOf('\0') >= 0
                || !pass.equals(pass1)) {

            response.sendError(400,
                "Invalid registration details.");
            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        HttpSession session = request.getSession(true);

        synchronized (session) {

            Long lastSent = (Long) session.getAttribute(
                "REGISTRATION_LAST_SENT");

            long now = System.currentTimeMillis();

            if (lastSent != null && now - lastSent < 60000) {
                response.sendError(429,
                    "Please wait 60 seconds before requesting another OTP.");
                return;
            }

            session.setAttribute("REGISTRATION_LAST_SENT", now);

            Data user = new Data();

            user.setName(name.trim());
            user.setEmail(email);
            user.setPhone(Long.parseLong(phone));
            user.setAddress(address.trim());
            user.setPassword(pass);

            String otp = OtpService.generateOtp(
                session, "REGISTER", email);

            try {

                EmailService.sendEmail(
                    email,
                    "Tour and Travel - Registration OTP",
                    "Your registration OTP is: " + otp
                    + "\nThis OTP is valid for 5 minutes."
                    + "\nDo not share this OTP with anyone."
                );

                session.setAttribute(
                    "PENDING_REGISTRATION", user);

                session.setAttribute(
                    "REGISTRATION_EXPIRY", now + 300000L);

            } catch (IOException e) {

                OtpService.clearOtp(session, "REGISTER");

                session.removeAttribute(
                    "PENDING_REGISTRATION");

                session.removeAttribute(
                    "REGISTRATION_EXPIRY");

                response.sendError(503,
                    "Unable to send OTP. Please try again later.");

                return;
            }
        }

        chain.doFilter(request, response);
    }
}
