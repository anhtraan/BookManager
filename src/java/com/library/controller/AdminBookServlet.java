package com.library.controller;

import com.library.dal.BookDAO;
import com.library.dal.CategoryDAO;
import com.library.model.Book;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "AdminBookServlet", urlPatterns = {"/admin/books"})
public class AdminBookServlet extends HttpServlet {

    private final BookDAO bookDAO = new BookDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String keyword = req.getParameter("keyword");
        String catParam = req.getParameter("categoryId");
        Integer categoryId = null;
        if (catParam != null && !catParam.isEmpty()) {
            try {
                categoryId = Integer.parseInt(catParam);
            } catch (NumberFormatException ignored) {
            }
        }

        try {
            req.setAttribute("categories", categoryDAO.findAll());
            req.setAttribute("books", bookDAO.searchBooks(keyword, categoryId, true));
            req.setAttribute("keyword", keyword);
            req.setAttribute("selectedCategoryId", categoryId);

            String editId = req.getParameter("editId");
            if (editId != null && !editId.isEmpty()) {
                try {
                    req.setAttribute("editBook", bookDAO.findById(Integer.parseInt(editId)));
                } catch (NumberFormatException ignored) {
                }
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Lỗi tải danh sách đầu sách: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/books.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        HttpSession session = req.getSession();

        if ("add".equals(action) || "update".equals(action)) {
            String title = req.getParameter("title");
            String author = req.getParameter("author");
            String description = req.getParameter("description");
            String catParam = req.getParameter("categoryId");

            if (title == null || title.trim().isEmpty()
                    || author == null || author.trim().isEmpty()
                    || catParam == null || catParam.isEmpty()) {
                session.setAttribute("flashError", "Vui lòng nhập đầy đủ Tên sách, Tác giả và Thể loại.");
                resp.sendRedirect(req.getContextPath() + "/admin/books");
                return;
            }

            try {
                Book b = new Book();
                b.setCategoryId(Integer.parseInt(catParam));
                b.setTitle(title);
                b.setAuthor(author);
                b.setDescription(description);
                b.setImageUrl(req.getParameter("imageUrl"));

                String err;
                if ("add".equals(action)) {
                    err = bookDAO.insert(b);
                    if (err == null) {
                        session.setAttribute("flashSuccess", "Đã thêm đầu sách mới.");
                    }
                } else {
                    b.setBookId(Integer.parseInt(req.getParameter("bookId")));
                    err = bookDAO.update(b);
                    if (err == null) {
                        session.setAttribute("flashSuccess", "Đã cập nhật đầu sách.");
                    }
                }
                if (err != null) {
                    session.setAttribute("flashError", err);
                }
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Dữ liệu số không hợp lệ.");
            }
        } else if ("delete".equals(action)) {
            try {
                int bookId = Integer.parseInt(req.getParameter("bookId"));
                String err = bookDAO.delete(bookId);
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else {
                    session.setAttribute("flashSuccess", "Đã xóa đầu sách.");
                }
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Mã sách không hợp lệ.");
            }
        }

        resp.sendRedirect(req.getContextPath() + "/admin/books");
    }
}

