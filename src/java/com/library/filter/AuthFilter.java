package com.library.filter;

import com.library.dal.UserDAO;
import com.library.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String ctx = req.getContextPath();
        String uri = req.getRequestURI().substring(ctx.length());

        // Bỏ qua tài nguyên tĩnh
        if (uri.startsWith("/css/") || uri.startsWith("/js/") || uri.startsWith("/images/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        // Đồng bộ trạng thái khóa tài khoản nếu người dùng đang đăng nhập
        if (currentUser != null) {
            try {
                User fresh = userDAO.findById(currentUser.getUserId());
                if (fresh == null || "LOCKED".equals(fresh.getStatus())) {
                    session.invalidate();
                    HttpSession newSession = req.getSession(true);
                    newSession.setAttribute("flashError", "Tài khoản của bạn đã bị khóa hoặc không còn tồn tại.");
                    resp.sendRedirect(ctx + "/login");
                    return;
                }
                session.setAttribute("currentUser", fresh);
                currentUser = fresh;
            } catch (SQLException ignored) {
            }
        }

        if (uri.startsWith("/admin/")) {
            if (currentUser == null) {
                req.getSession(true).setAttribute("flashError", "Vui lòng đăng nhập bằng tài khoản Admin.");
                resp.sendRedirect(ctx + "/login");
                return;
            }
            if (!"ADMIN".equals(currentUser.getRole())) {
                req.getSession(true).setAttribute("flashError", "Bạn không có quyền truy cập khu vực Admin.");
                resp.sendRedirect(ctx + "/books");
                return;
            }
        } else if (uri.startsWith("/user/")) {
            if (currentUser == null) {
                req.getSession(true).setAttribute("flashError", "Vui lòng đăng nhập để sử dụng chức năng mượn sách.");
                resp.sendRedirect(ctx + "/login");
                return;
            }
            if (!"USER".equals(currentUser.getRole())) {
                req.getSession(true).setAttribute("flashError", "Chức năng này chỉ dành cho tài khoản User.");
                resp.sendRedirect(ctx + "/books");
                return;
            }
        } else if (uri.equals("/register") && currentUser != null) {
            resp.sendRedirect(ctx + "/books");
            return;
        }

        chain.doFilter(request, response);
    }
}

