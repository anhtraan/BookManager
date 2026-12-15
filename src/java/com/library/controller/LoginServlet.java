package com.library.controller;

import com.library.dal.UserDAO;
import com.library.model.User;
import com.library.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("currentUser") != null) {
            resp.sendRedirect(req.getContextPath() + "/books");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String phone = req.getParameter("phoneNumber");
        String password = req.getParameter("password");

        if (phone == null || phone.trim().isEmpty() || password == null || password.isEmpty()) {
            req.setAttribute("error", "Vui lòng nhập đầy đủ số điện thoại và mật khẩu.");
            req.setAttribute("phoneNumber", phone);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        try {
            String hash = PasswordUtil.sha256(password);
            User user = userDAO.login(phone, hash);
            if (user == null) {
                req.setAttribute("error", "Sai số điện thoại hoặc mật khẩu!");
                req.setAttribute("phoneNumber", phone);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }
            if ("LOCKED".equals(user.getStatus())) {
                req.setAttribute("error", "Tài khoản của bạn đã bị khóa, không thể đăng nhập!");
                req.setAttribute("phoneNumber", phone);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }

            HttpSession session = req.getSession(true);
            String pending = (String) session.getAttribute("pendingRedirect");
            session.removeAttribute("pendingRedirect");
            session.setAttribute("currentUser", user);

            String ctx = req.getContextPath();
            if (isAllowedRedirect(pending, user.getRole())) {
                resp.sendRedirect(ctx + pending);
            } else if ("ADMIN".equals(user.getRole())) {
                resp.sendRedirect(ctx + "/admin/borrows");
            } else {
                resp.sendRedirect(ctx + "/user/borrows");
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Lỗi hệ thống: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }

    private boolean isAllowedRedirect(String path, String role) {
        if (path == null || !path.startsWith("/") || path.startsWith("//")) {
            return false;
        }
        if ("ADMIN".equals(role)) {
            return !path.equals("/user") && !path.startsWith("/user/");
        }
        return !path.equals("/admin") && !path.startsWith("/admin/");
    }
}

