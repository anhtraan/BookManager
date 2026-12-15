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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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
            List<Book> books = bookDAO.searchBooks(keyword, categoryId, true);
            books.sort(Comparator.comparingInt(Book::getBookId));
            req.setAttribute("books", books);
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

        if ("add".equals(action)) {
            String[] titles = req.getParameterValues("title");
            String[] authors = req.getParameterValues("author");
            String[] catParams = req.getParameterValues("categoryId");
            String[] descriptions = req.getParameterValues("description");
            String[] imageUrls = req.getParameterValues("imageUrl");
            String[] copyCountsParam = req.getParameterValues("initialCopies");

            if (titles == null || authors == null || catParams == null
                    || titles.length == 0 || titles.length != authors.length || titles.length != catParams.length) {
                session.setAttribute("flashError", "Vui lòng nhập đầy đủ thông tin các đầu sách mới.");
                resp.sendRedirect(req.getContextPath() + "/admin/books");
                return;
            }

            List<Book> newBooks = new ArrayList<>();
            List<Integer> copyCounts = new ArrayList<>();
            int totalCopiesAdded = 0;

            try {
                for (int i = 0; i < titles.length; i++) {
                    String title = titles[i];
                    String author = authors[i];
                    String catParam = catParams[i];
                    if (title == null || title.trim().isEmpty()
                            || author == null || author.trim().isEmpty()
                            || catParam == null || catParam.trim().isEmpty()) {
                        session.setAttribute("flashError",
                                "Dòng sách #" + (i + 1) + ": Vui lòng nhập đầy đủ Tên sách, Tác giả và Thể loại.");
                        resp.sendRedirect(req.getContextPath() + "/admin/books");
                        return;
                    }

                    int qty = 1;
                    if (copyCountsParam != null && i < copyCountsParam.length
                            && copyCountsParam[i] != null && !copyCountsParam[i].trim().isEmpty()) {
                        qty = Integer.parseInt(copyCountsParam[i].trim());
                    }
                    if (qty < 0 || qty > 100) {
                        session.setAttribute("flashError",
                                "Dòng sách #" + (i + 1) + ": Tổng số cuốn phải từ 0 đến 100.");
                        resp.sendRedirect(req.getContextPath() + "/admin/books");
                        return;
                    }

                    Book b = new Book();
                    b.setCategoryId(Integer.parseInt(catParam.trim()));
                    b.setTitle(title);
                    b.setAuthor(author);
                    b.setDescription((descriptions != null && i < descriptions.length) ? descriptions[i] : null);
                    b.setImageUrl((imageUrls != null && i < imageUrls.length) ? imageUrls[i] : null);
                    newBooks.add(b);
                    copyCounts.add(qty);
                    totalCopiesAdded += qty;
                }

                String err = bookDAO.insertBooksWithCopies(newBooks, copyCounts);
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else {
                    session.setAttribute("flashSuccess",
                            "Đã thêm " + newBooks.size() + " đầu sách mới (tổng " + totalCopiesAdded + " bản sao vào kho).");
                }
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Dữ liệu số (Thể loại hoặc Tổng số cuốn) không hợp lệ.");
            }
        } else if ("update".equals(action)) {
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
                b.setBookId(Integer.parseInt(req.getParameter("bookId")));
                b.setCategoryId(Integer.parseInt(catParam));
                b.setTitle(title);
                b.setAuthor(author);
                b.setDescription(description);
                b.setImageUrl(req.getParameter("imageUrl"));

                String qtyParam = req.getParameter("totalCopies");
                String err = (qtyParam == null || qtyParam.trim().isEmpty())
                        ? bookDAO.update(b)
                        : bookDAO.updateWithQuantity(b, Integer.parseInt(qtyParam.trim()));
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else {
                    session.setAttribute("flashSuccess", "Đã cập nhật đầu sách.");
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

