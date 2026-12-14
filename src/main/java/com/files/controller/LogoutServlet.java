package com.files.controller;

import java.io.IOException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {

            String token =
                (String) session.getAttribute("CSRF_TOKEN");

            if (token == null ||
                !token.equals(request.getParameter("csrfToken"))) {

                response.sendError(403, "Invalid CSRF token.");
                return;
            }

            session.invalidate();
        }

        response.setHeader("Cache-Control", "no-store");

        response.sendRedirect(
            request.getContextPath() + "/Index.jsp");
    }
}
