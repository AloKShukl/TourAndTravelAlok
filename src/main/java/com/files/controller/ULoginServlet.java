package com.files.controller;

import com.files.entites.Data;
import com.files.entites.Datadao;

import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ULoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        String email = request.getParameter("inemail");
        String password = request.getParameter("inpassword");

        if (email == null || email.isBlank()
                || email.length() > 150
                || password == null || password.isBlank()) {

            request.getRequestDispatcher("/wrong.jsp")
                   .forward(request, response);
            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        Data user = new Datadao().checklogin(email, password);

        if (user == null) {
            request.getRequestDispatcher("/wrong.jsp")
                   .forward(request, response);
            return;
        }

        String role = user.getRole();

        if (!"ADMIN".equals(role) && !"USER".equals(role)) {
            response.sendError(403, "Invalid account role.");
            return;
        }

        HttpSession oldSession = request.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession session = request.getSession(true);

        session.setMaxInactiveInterval(1800);

        session.setAttribute("AUTH_EMAIL", user.getEmail());
        session.setAttribute("AUTH_NAME", user.getName());
        session.setAttribute("AUTH_ROLE", role);

        session.setAttribute(
            "CSRF_TOKEN", UUID.randomUUID().toString());

        request.setAttribute("name", user.getName());
        request.setAttribute("email", user.getEmail());
        request.setAttribute("phone", user.getPhone());
        request.setAttribute("Address", user.getAddress());
        request.setAttribute(
            "imageFileName", user.getImageFileName());

        if ("ADMIN".equals(role)) {

            request.getRequestDispatcher(
                "/AdminProfile.jsp?Page=1"
            ).forward(request, response);

        } else {

            request.getRequestDispatcher("/Profile.jsp")
                   .forward(request, response);
        }
    }
}
