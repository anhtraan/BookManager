package com.library.controller;

import com.library.dal.UserDAO;
import com.library.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "AdminUserServlet", urlPatterns = {"/admin/users"})
public class AdminUserServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("users", userDAO.findAllWithBorrowStats());
        } catch (SQLException e) {
            req.setAttribute("error", "Lỗi tải danh sách người dùng: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");
        String action = req.getParameter("action");

        try {
            int targetId = Integer.parseInt(req.getParameter("userId"));
            if (targetId == currentUser.getUserId()) {
                session.setAttribute("flashError", "Không thể tự khóa hoặc xóa tài khoản đang đăng nhập!");
                resp.sendRedirect(req.getContextPath() + "/admin/users");
                return;
            }

            String err = null;
            String msg = null;
            if ("lock".equals(action)) {
                err = userDAO.updateStatus(targetId, "LOCKED");
                msg = "Đã khóa tài khoản.";
            } else if ("unlock".equals(action)) {
                err = userDAO.updateStatus(targetId, "ACTIVE");
                msg = "Đã mở khóa tài khoản.";
            } else if ("delete".equals(action)) {
                err = userDAO.deleteUser(targetId);
                msg = "Đã xóa tài khoản.";
            }

            if (err != null) {
                session.setAttribute("flashError", err);
            } else if (msg != null) {
                session.setAttribute("flashSuccess", msg);
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flashError", "Mã người dùng không hợp lệ.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/users");
    }
}

