package com.library.controller;

import com.library.dal.BorrowDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "AdminBorrowServlet", urlPatterns = {"/admin/borrows"})
public class AdminBorrowServlet extends HttpServlet {

    private final BorrowDAO borrowDAO = new BorrowDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String filter = req.getParameter("filter");
        if (filter == null || (!"due_soon".equals(filter) && !"overdue".equals(filter))) {
            filter = "all";
        }
        try {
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
