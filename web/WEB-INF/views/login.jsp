<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Đăng nhập - Thư viện"/>
</jsp:include>

<div class="card auth-box">
    <h2>Đăng nhập hệ thống</h2>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <div class="form-group">
            <label for="phoneNumber">Số điện thoại</label>
            <input type="text" id="phoneNumber" name="phoneNumber" inputmode="tel" autocomplete="tel" value="<c:out value='${phoneNumber}'/>" required autofocus placeholder="Nhập số điện thoại...">
        </div>
        <div class="form-group">
            <label for="password">Mật khẩu</label>
            <input type="password" id="password" name="password" autocomplete="current-password" required placeholder="Nhập mật khẩu...">
        </div>
        <button type="submit" class="btn btn-primary" style="width: 100%; margin-top: 6px;">Đăng nhập</button>
    </form>

    <p style="margin-top: 14px; font-size: 0.92rem;">
        Chưa có tài khoản? <a href="${pageContext.request.contextPath}/register">Đăng ký ngay</a>
    </p>

    <div class="alert alert-info" style="margin-top: 16px; margin-bottom: 0; font-size: 0.85rem;">
        <strong>Tài khoản mẫu (mật khẩu: 123456):</strong><br>
        &bull; Admin: <code>0900000001</code><br>
        &bull; User 1 (có sách sắp hạn / hạn cuối / quá hạn): <code>0911111111</code><br>
        &bull; User bị khóa: <code>0933333333</code>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

