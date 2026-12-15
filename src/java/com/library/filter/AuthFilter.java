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

        // Chống cache trình duyệt sau khi đăng xuất
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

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

        boolean isAdminRoute = uri.equals("/admin") || uri.startsWith("/admin/");
        boolean isUserRoute = uri.equals("/user") || uri.startsWith("/user/");
        boolean isPublicAuthRoute = uri.equals("/login") || uri.equals("/register") || uri.equals("/logout");
        boolean isDefaultRoute = uri.isEmpty() || uri.equals("/") || uri.equals("/index.jsp");

        if (isDefaultRoute) {
            if (currentUser == null) {
                resp.sendRedirect(ctx + "/login");
            } else if ("ADMIN".equals(currentUser.getRole())) {
                resp.sendRedirect(ctx + "/admin/borrows");
            } else {
                resp.sendRedirect(ctx + "/user/borrows");
            }
            return;
        }

        if (isAdminRoute) {
            if (currentUser == null) {
                HttpSession s = req.getSession(true);
                savePendingRedirect(req, s, uri);
                s.setAttribute("flashError", "Vui lòng đăng nhập bằng tài khoản Admin.");
                resp.sendRedirect(ctx + "/login");
                return;
            }
            if (!"ADMIN".equals(currentUser.getRole())) {
                req.getSession(true).setAttribute("flashError", "Bạn không có quyền truy cập khu vực Admin.");
                resp.sendRedirect(ctx + "/books");
                return;
            }
            if (uri.equals("/admin") || uri.equals("/admin/")) {
                resp.sendRedirect(ctx + "/admin/borrows");
                return;
            }
        } else if (isUserRoute) {
            if (currentUser == null) {
                HttpSession s = req.getSession(true);
                savePendingRedirect(req, s, uri);
                s.setAttribute("flashError", "Vui lòng đăng nhập để sử dụng chức năng mượn sách.");
                resp.sendRedirect(ctx + "/login");
                return;
            }
            if (!"USER".equals(currentUser.getRole())) {
                req.getSession(true).setAttribute("flashError", "Chức năng này chỉ dành cho tài khoản User.");
                resp.sendRedirect(ctx + "/books");
                return;
            }
            if (uri.equals("/user") || uri.equals("/user/")) {
                resp.sendRedirect(ctx + "/user/borrows");
                return;
            }
        } else if (isPublicAuthRoute) {
            if (uri.equals("/register") && currentUser != null) {
                resp.sendRedirect(ctx + "/books");
                return;
            }
        } else if (currentUser == null) {
            // Chưa đăng nhập không thể truy cập trực tiếp các trang như /books, /home,...
            HttpSession s = req.getSession(true);
            savePendingRedirect(req, s, uri);
            s.setAttribute("flashError", "Vui lòng đăng nhập để tiếp tục.");
            resp.sendRedirect(ctx + "/login");
            return;
        }

        chain.doFilter(request, response);
    }

    private void savePendingRedirect(HttpServletRequest req, HttpSession session, String uri) {
        if ("GET".equalsIgnoreCase(req.getMethod()) && !uri.equals("/login") && !uri.equals("/register")) {
            String query = req.getQueryString();
            String target = (query != null && !query.isEmpty()) ? (uri + "?" + query) : uri;
            session.setAttribute("pendingRedirect", target);
        }
    }
}

