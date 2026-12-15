package com.library.controller;

import com.library.dal.BookDAO;
import com.library.dal.BorrowDAO;
import com.library.model.Borrow;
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

@WebServlet(name = "UserBorrowServlet", urlPatterns = {"/user/borrows", "/user/borrow", "/user/cancel", "/user/renew"})
public class UserBorrowServlet extends HttpServlet {

    private final BorrowDAO borrowDAO = new BorrowDAO();
    private final BookDAO bookDAO = new BookDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        try {
            List<Borrow> all = borrowDAO.findByUserId(user.getUserId());
            List<Borrow> borrowingList = new ArrayList<>();
            List<Borrow> pendingList = new ArrayList<>();
            List<Borrow> historyList = new ArrayList<>();

            int overdueCount = 0;
            int dueTodayCount = 0;
            int dueSoonCount = 0;

            for (Borrow b : all) {
                switch (b.getStatus()) {
                    case "BORROWING":
                        borrowingList.add(b);
                        if (b.isOverdue()) {
                            overdueCount++;
                        } else if (b.isDueToday()) {
                            dueTodayCount++;
                        } else if (b.isDueSoon()) {
                            dueSoonCount++;
                        }
                        break;
                    case "PENDING":
                        pendingList.add(b);
                        break;
                    default:
                        historyList.add(b);
                        break;
                }
            }

            req.setAttribute("borrowingList", borrowingList);
            req.setAttribute("pendingList", pendingList);
            req.setAttribute("historyList", historyList);
            req.setAttribute("activeQuota", borrowingList.size() + pendingList.size());
            req.setAttribute("overdueCount", overdueCount);
            req.setAttribute("dueTodayCount", dueTodayCount);
            req.setAttribute("dueSoonCount", dueSoonCount);
            req.setAttribute("books", bookDAO.searchBooks(null, null, false));
            req.setAttribute("activeBookIds", borrowDAO.findActiveBookIdsByUser(user.getUserId()));
        } catch (SQLException e) {
            req.setAttribute("error", "Lỗi tải danh sách mượn: " + e.getMessage());
        }

        req.getRequestDispatcher("/WEB-INF/views/user/my-borrows.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("currentUser");
        String path = req.getServletPath();
        String ctx = req.getContextPath();

        if ("/user/borrow".equals(path)) {
            String target = "borrows".equals(req.getParameter("from")) ? "/user/borrows" : "/books";
            try {
                Set<Integer> selected = new LinkedHashSet<>();
                String[] multiParams = req.getParameterValues("bookIds");
                if (multiParams != null) {
                    for (String p : multiParams) {
                        if (p != null && !p.trim().isEmpty()) {
                            selected.add(Integer.parseInt(p.trim()));
                        }
                    }
                }
                String singleParam = req.getParameter("bookId");
                if (singleParam != null && !singleParam.trim().isEmpty()) {
                    selected.add(Integer.parseInt(singleParam.trim()));
                }

                if (selected.isEmpty()) {
                    session.setAttribute("flashError", "Vui lòng chọn ít nhất 1 cuốn sách để tạo đơn mượn.");
                } else {
                    List<Integer> bookIds = new ArrayList<>(selected);
                    String err = borrowDAO.requestBorrowMultiple(user.getUserId(), bookIds);
                    if (err != null) {
                        session.setAttribute("flashError", err);
                    } else if (bookIds.size() > 1) {
                        session.setAttribute("flashSuccess",
                                "Đã tạo đơn mượn " + bookIds.size() + " cuốn sách! Vui lòng chờ thủ thư duyệt.");
                    } else {
                        session.setAttribute("flashSuccess",
                                "Đã gửi yêu cầu mượn sách! Vui lòng chờ thủ thư duyệt.");
                    }
                }
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Mã sách không hợp lệ.");
            }
            resp.sendRedirect(ctx + target);
            return;
        }

        if ("/user/cancel".equals(path)) {
            try {
                int borrowId = Integer.parseInt(req.getParameter("borrowId"));
                String err = borrowDAO.cancelRequest(borrowId, user.getUserId());
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else {
                    session.setAttribute("flashSuccess", "Đã hủy yêu cầu mượn sách.");
                }
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Mã phiếu không hợp lệ.");
            }
            resp.sendRedirect(ctx + "/user/borrows");
            return;
        }

        if ("/user/renew".equals(path)) {
            try {
                int borrowId = Integer.parseInt(req.getParameter("borrowId"));
                String err = borrowDAO.renewBorrow(borrowId, user.getUserId());
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else {
                    session.setAttribute("flashSuccess", "Gia hạn thành công! Hạn trả mới đã được cộng thêm 7 ngày.");
                }
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Mã phiếu không hợp lệ.");
            }
            resp.sendRedirect(ctx + "/user/borrows");
        }
    }
}

