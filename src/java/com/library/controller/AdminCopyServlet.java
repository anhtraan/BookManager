package com.library.controller;

import com.library.dal.BookCopyDAO;
import com.library.dal.BookDAO;
import com.library.model.Book;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "AdminCopyServlet", urlPatterns = {"/admin/copies"})
public class AdminCopyServlet extends HttpServlet {

    private final BookDAO bookDAO = new BookDAO();
    private final BookCopyDAO copyDAO = new BookCopyDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String bookIdParam = req.getParameter("bookId");
        if (bookIdParam == null || bookIdParam.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/admin/books");
            return;
        }
        try {
            int bookId = Integer.parseInt(bookIdParam);
            Book book = bookDAO.findById(bookId);
            if (book == null) {
                req.getSession().setAttribute("flashError", "Không tìm thấy tựa sách.");
                resp.sendRedirect(req.getContextPath() + "/admin/books");
                return;
            }
            req.setAttribute("book", book);
            req.setAttribute("copies", copyDAO.findByBookId(bookId));
        } catch (NumberFormatException | SQLException e) {
            req.setAttribute("error", "Lỗi tải danh sách bản sao: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/copies.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        String action = req.getParameter("action");
        String bookIdParam = req.getParameter("bookId");
        int bookId;
        try {
            bookId = Integer.parseInt(bookIdParam);
        } catch (NumberFormatException e) {
            session.setAttribute("flashError", "Mã sách không hợp lệ.");
            resp.sendRedirect(req.getContextPath() + "/admin/books");
            return;
        }

        if ("add".equals(action)) {
            String barcode = req.getParameter("barcode");
            if (barcode == null || barcode.trim().isEmpty()) {
                session.setAttribute("flashError", "Vui lòng nhập mã vạch.");
            } else if (barcode.trim().contains(" ")) {
                session.setAttribute("flashError", "Mã vạch không được chứa khoảng trắng.");
            } else {
                String err = copyDAO.insert(bookId, barcode);
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else {
                    session.setAttribute("flashSuccess", "Đã thêm bản sao mới.");
                }
            }
        } else if ("addBatch".equals(action)) {
            try {
                int quantity = Integer.parseInt(req.getParameter("quantity"));
                String err = copyDAO.insertBatch(bookId, quantity);
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else {
                    session.setAttribute("flashSuccess", "Đã thêm nhanh " + quantity + " bản sao vào kho.");
                }
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Số lượng bản sao không hợp lệ.");
            }
        } else if ("delete".equals(action)) {
            try {
                int copyId = Integer.parseInt(req.getParameter("copyId"));
                String err = copyDAO.delete(copyId);
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else {
                    session.setAttribute("flashSuccess", "Đã xóa bản sao.");
                }
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Mã bản sao không hợp lệ.");
            }
        }

        resp.sendRedirect(req.getContextPath() + "/admin/copies?bookId=" + bookId);
    }
}
