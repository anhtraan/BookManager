package com.library.controller;

import com.library.dal.CategoryDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "AdminCategoryServlet", urlPatterns = {"/admin/categories"})
public class AdminCategoryServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("categories", categoryDAO.findAll());
            String editId = req.getParameter("editId");
            if (editId != null && !editId.isEmpty()) {
                try {
                    req.setAttribute("editCategory", categoryDAO.findById(Integer.parseInt(editId)));
                } catch (NumberFormatException ignored) {
                }
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Lỗi tải thể loại: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        HttpSession session = req.getSession();

        if ("add".equals(action)) {
            String name = req.getParameter("categoryName");
            if (name == null || name.trim().isEmpty()) {
                session.setAttribute("flashError", "Tên thể loại không được để trống.");
            } else {
                String err = categoryDAO.insert(name);
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else {
                    session.setAttribute("flashSuccess", "Đã thêm thể loại mới.");
                }
            }
        } else if ("update".equals(action)) {
            try {
                int id = Integer.parseInt(req.getParameter("categoryId"));
                String name = req.getParameter("categoryName");
                if (name == null || name.trim().isEmpty()) {
                    session.setAttribute("flashError", "Tên thể loại không được để trống.");
                } else {
                    String err = categoryDAO.update(id, name);
                    if (err != null) {
                        session.setAttribute("flashError", err);
                    } else {
                        session.setAttribute("flashSuccess", "Đã cập nhật thể loại.");
                    }
                }
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Mã thể loại không hợp lệ.");
            }
        } else if ("delete".equals(action)) {
            try {
                int id = Integer.parseInt(req.getParameter("categoryId"));
                String err = categoryDAO.delete(id);
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else {
                    session.setAttribute("flashSuccess", "Đã xóa thể loại.");
                }
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Mã thể loại không hợp lệ.");
            }
        }

        resp.sendRedirect(req.getContextPath() + "/admin/categories");
    }
}

