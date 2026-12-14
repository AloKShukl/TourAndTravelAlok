package com.files.controller;

import com.files.entites.Data;
import com.files.entites.Datadao;
import com.files.service.OtpService;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendError(400,
                "Registration session expired.");
            return;
        }

        Data user;

        synchronized (session) {

            user = (Data) session.getAttribute(
                "PENDING_REGISTRATION");

            Long expiry = (Long) session.getAttribute(
                "REGISTRATION_EXPIRY");

            if (user == null || expiry == null
                    || System.currentTimeMillis() >= expiry) {

                session.removeAttribute("PENDING_REGISTRATION");
                session.removeAttribute("REGISTRATION_EXPIRY");

                OtpService.clearOtp(session, "REGISTER");

                response.sendError(400,
                    "Registration expired. Please register again.");
                return;
            }

            String enteredOtp = request.getParameter("myotp");

            boolean verified = OtpService.verifyOtp(
                session,
                "REGISTER",
                user.getEmail(),
                enteredOtp
            );

            if (!verified) {
                response.sendError(400,
                    "Invalid or expired OTP.");
                return;
            }

            session.removeAttribute("PENDING_REGISTRATION");
            session.removeAttribute("REGISTRATION_EXPIRY");
        }

        int status = new Datadao().insertRecord(user);

        user.setPassword(null);

        if (status == 1) {

            request.changeSessionId();

            response.setContentType(
                "text/html;charset=UTF-8");

            response.getWriter().print(
                "<h2>Registration successful!</h2>"
                + "<p>You can now login.</p>"
                + "<a href='Index.jsp'>Go to Login</a>"
            );

        } else {

            response.sendError(400,
                "Unable to register. Please try again.");
        }
    }
}
