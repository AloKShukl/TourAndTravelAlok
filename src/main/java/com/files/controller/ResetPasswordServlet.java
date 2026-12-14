package com.files.controller;

import com.files.entites.Datadao;
import com.files.service.OtpService;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ResetPasswordServlet extends HttpServlet {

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
                "Invalid or expired reset request.");
            return;
        }

        String email;
        String password;

        synchronized (session) {

            email = (String) session.getAttribute("RESET_EMAIL");

            password = (String) session.getAttribute(
                "RESET_PASSWORD");

            Long expiry = (Long) session.getAttribute(
                "RESET_EXPIRY");

            if (email == null || password == null
                    || expiry == null
                    || System.currentTimeMillis() >= expiry) {

                session.removeAttribute("RESET_EMAIL");
                session.removeAttribute("RESET_PASSWORD");
                session.removeAttribute("RESET_EXPIRY");

                OtpService.clearOtp(session, "RESET");

                response.sendError(400,
                    "Invalid or expired reset request.");
                return;
            }

            String enteredOtp = request.getParameter("myotp");

            if (!OtpService.verifyOtp(
                    session, "RESET", email, enteredOtp)) {

                response.sendError(400,
                    "Invalid or expired OTP.");
                return;
            }

            session.removeAttribute("RESET_EMAIL");
            session.removeAttribute("RESET_PASSWORD");
            session.removeAttribute("RESET_EXPIRY");
        }

        int status = new Datadao().UpdatePass(password, email);

        if (status == 1) {

            session.invalidate();

            request.setAttribute("RESET_SUCCESS", Boolean.TRUE);

            request.getRequestDispatcher(
                "/SuccessfullResetPass.jsp"
            ).forward(request, response);

        } else {

            response.sendError(400,
                "Unable to reset password.");
        }
    }
}
