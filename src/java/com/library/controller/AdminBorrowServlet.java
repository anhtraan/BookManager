package com.library.controller;

import com.library.dal.BookDAO;
import com.library.dal.BorrowDAO;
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
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@WebServlet(name = "AdminBorrowServlet", urlPatterns = {"/admin/borrows"})
public class AdminBorrowServlet extends HttpServlet {

    private final BorrowDAO borrowDAO = new BorrowDAO();
    private final BookDAO bookDAO = new BookDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String filter = req.getParameter("filter");
        if (filter == null || (!"due_soon".equals(filter) && !"overdue".equals(filter))) {
            filter = "all";
        }
        try {
            List<User> readers = new ArrayList<>();
            for (User u : userDAO.findAllWithBorrowStats()) {
                if ("ACTIVE".equals(u.getStatus()) && "USER".equals(u.getRole())) {
                    readers.add(u);
                }
            }
            req.setAttribute("readers", readers);
            req.setAttribute("books", bookDAO.searchBooks(null, null, false));
            req.setAttribute("pendingList", borrowDAO.findPendingForAdmin());
            req.setAttribute("borrowingList", borrowDAO.findBorrowingForAdmin(filter));
            req.setAttribute("historyList", borrowDAO.findHistoryForAdmin());
            req.setAttribute("filter", filter);
        } catch (SQLException e) {
            req.setAttribute("error", "Lỗi tải danh sách phiếu mượn: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/borrows.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        String action = req.getParameter("action");
        String filter = req.getParameter("filter");
        if (!"due_soon".equals(filter) && !"overdue".equals(filter)) {
            filter = "all";
        }

        if ("create".equals(action)) {
            try {
                int userId = Integer.parseInt(req.getParameter("userId"));
                String[] rawBookIds = req.getParameterValues("bookIds");
                Set<Integer> selected = new LinkedHashSet<>();
                if (rawBookIds != null) {
                    for (String id : rawBookIds) {
                        if (id != null && !id.trim().isEmpty()) {
                            selected.add(Integer.parseInt(id.trim()));
                        }
                    }
                }
                List<Integer> bookIds = new ArrayList<>(selected);
                boolean immediate = !"pending".equals(req.getParameter("mode"));
                String err = borrowDAO.createBorrowOrderByAdmin(userId, bookIds, immediate);
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else if (immediate) {
                    session.setAttribute("flashSuccess",
                            "Đã tạo đơn mượn (" + bookIds.size() + " sách) và giao sách ngay (hạn trả +7 ngày).");
                } else {
                    session.setAttribute("flashSuccess",
                            "Đã tạo đơn mượn chờ duyệt (" + bookIds.size() + " sách).");
                }
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Vui lòng chọn bạn đọc và sách hợp lệ.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/borrows?filter=" + filter);
            return;
        }

        try {
            int borrowId = Integer.parseInt(req.getParameter("borrowId"));
            String err = null;
            String msg = null;

            if ("approve".equals(action)) {
                err = borrowDAO.approveBorrow(borrowId);
                msg = "Đã duyệt phiếu mượn và gán sách (hạn trả +7 ngày).";
            } else if ("reject".equals(action)) {
                err = borrowDAO.rejectBorrow(borrowId);
                msg = "Đã từ chối yêu cầu mượn.";
            } else if ("return".equals(action)) {
                err = borrowDAO.markReturned(borrowId);
                msg = "Đã ghi nhận trả sách. Cuốn sách đã trở về trạng thái rảnh.";
            } else if ("lost".equals(action)) {
                err = borrowDAO.markLost(borrowId);
                msg = "Đã ghi nhận mất sách. Số lượng tựa sách đã tự động giảm.";
            }

            if (err != null) {
                session.setAttribute("flashError", err);
            } else if (msg != null) {
                session.setAttribute("flashSuccess", msg);
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flashError", "Mã phiếu mượn không hợp lệ.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/borrows?filter=" + filter);
    }
}
