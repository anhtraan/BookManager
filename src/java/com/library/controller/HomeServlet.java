package com.library.controller;

import com.library.dal.BookDAO;
import com.library.dal.BorrowDAO;
import com.library.dal.CategoryDAO;
import com.library.model.Book;
import com.library.model.Category;
import com.library.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(name = "HomeServlet", urlPatterns = {"/books", "/home"})
public class HomeServlet extends HttpServlet {

    private final BookDAO bookDAO = new BookDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final BorrowDAO borrowDAO = new BorrowDAO();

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
            List<Category> categories = categoryDAO.findAll();
            // K1 & U1: loại bỏ tựa sách nếu mọi bản sao đều đã mất
            List<Book> books = bookDAO.searchBooks(keyword, categoryId, false);

            req.setAttribute("categories", categories);
            req.setAttribute("books", books);
            req.setAttribute("keyword", keyword);
            req.setAttribute("selectedCategoryId", categoryId);

            HttpSession session = req.getSession(false);
            User user = (session != null) ? (User) session.getAttribute("currentUser") : null;
            if (user != null && "USER".equals(user.getRole())) {
                req.setAttribute("activeQuota", borrowDAO.countActiveQuota(user.getUserId()));
                req.setAttribute("activeBookIds", borrowDAO.findActiveBookIdsByUser(user.getUserId()));
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Lỗi tải danh mục sách: " + e.getMessage());
        }

        req.getRequestDispatcher("/WEB-INF/views/books.jsp").forward(req, resp);
    }
}

