package com.files.controller;

import java.io.IOException;
import java.util.Set;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class AuthorizationFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;

    private static final Set<String> ADMIN_PATHS = Set.of(
        "/UserManagementServlet",
        "/AdminProfile.jsp",
        "/DeleteUser.jsp",
        "/UpdateUserByAdmin.jsp",
        "/viewUser.jsp",
        "/SearchUserServlet",
        "/UpdateUserbyAdminServlet",
        "/SendMailServlet"
    );

    private static final Set<String> USER_PATHS = Set.of(
        "/ProfileImageServlet",
        "/Profile.jsp",
        "/Changeprofile.jsp",
        "/AboutUser.jsp",
        "/UpdateUser.jsp",
        "/Update.jsp",
        "/ProfileUpdateServlet",
        "/LogoutServlet"
    );

    private static final Set<String> TEMP_BLOCKED = Set.of(
        "/DeleteUser.jsp",
        "/Update.jsp",
        "/MailServlet",
        "/SendMailServlet",
        "/AboutUser.jsp",
        "/UpdateUser.jsp"
    );

    @Override
    protected void doFilter(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        String path = request.getServletPath();

        if (TEMP_BLOCKED.contains(path)) {
            response.sendError(503,
                "This feature is temporarily unavailable.");
            return;
        }

        boolean adminRequired = ADMIN_PATHS.contains(path);
        boolean loginRequired =
            adminRequired || USER_PATHS.contains(path);

        if (!loginRequired) {
            chain.doFilter(request, response);
            return;
        }

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("AUTH_EMAIL") == null) {

            response.sendRedirect(
                request.getContextPath() + "/Index.jsp");
            return;
        }

        String role =
            (String) session.getAttribute("AUTH_ROLE");

        if (!"ADMIN".equals(role) && !"USER".equals(role)) {
            response.sendError(403, "Access denied.");
            return;
        }

        if (Set.of("/Profile.jsp", "/Changeprofile.jsp",
                   "/ProfileImageServlet", "/ProfileUpdateServlet")
                   .contains(path) && !"USER".equals(role)) {
            response.sendError(403, "User access required.");
            return;
        }

        if (adminRequired && !"ADMIN".equals(role)) {
            response.sendError(403, "Admin access required.");
            return;
        }

        chain.doFilter(request, response);
    }
}
