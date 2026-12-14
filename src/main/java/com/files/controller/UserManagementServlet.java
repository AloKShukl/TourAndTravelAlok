package com.files.controller;

import com.files.entites.Data;
import com.files.entites.Datadao;

import java.io.IOException;
import java.util.Locale;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class UserManagementServlet extends HttpServlet {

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

        String action = request.getParameter("action");
        String email = request.getParameter("email");

        if (email == null || email.length() > 150 ||
            !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            response.sendError(400, "Invalid email.");
            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        Datadao dao = new Datadao();
        Data existing = dao.searchUser(email);

        if (existing == null) {
            response.sendError(404, "User not found.");
            return;
        }

        if (!"USER".equals(existing.getRole())) {
            response.sendError(403,
                "Protected account cannot be modified.");
            return;
        }

        int status;

        if ("update".equals(action)) {

            String name = request.getParameter("name");
            String phone = request.getParameter("phone");
            String address = request.getParameter("address");

            if (name == null || name.isBlank() ||
                name.length() > 100 ||
                phone == null || !phone.matches("[0-9]{10}") ||
                address == null || address.isBlank() ||
                address.length() > 255) {

                response.sendError(400, "Invalid user details.");
                return;
            }

            Data user = new Data();

            user.setEmail(email);
            user.setName(name.trim());
            user.setPhone(Long.parseLong(phone));
            user.setAddress(address.trim());

            status = dao.updaterecord(user);

        } else if ("delete".equals(action)) {

            status = dao.DeleteUser(email);

        } else {

            response.sendError(400, "Invalid action.");
            return;
        }

        if (status == 1) {

            response.sendRedirect(
                request.getContextPath() +
                "/AdminProfile.jsp?Page=1"
            );

        } else {

            response.sendError(400,
                "Unable to complete operation.");
        }
    }
}
