<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Đăng ký tài khoản - Thư viện"/>
</jsp:include>

<div class="card auth-box">
    <h2>Đăng ký tài khoản bạn đọc</h2>
    <form method="post" action="${pageContext.request.contextPath}/register">
        <div class="form-group">
            <label for="fullName">Họ và tên</label>
            <input type="text" id="fullName" name="fullName" autocomplete="name" value="<c:out value='${fullName}'/>" required placeholder="Ví dụ: Nguyễn Văn A">
        </div>
        <div class="form-group">
            <label for="phoneNumber">Số điện thoại</label>
            <input type="text" id="phoneNumber" name="phoneNumber" inputmode="tel" autocomplete="tel" value="<c:out value='${phoneNumber}'/>" required pattern="[0-9]{9,15}" maxlength="15" title="Chỉ gồm chữ số, từ 9 đến 15 ký tự" placeholder="Ví dụ: 0987654321">
        </div>
        <div class="form-group">
            <label for="password">Mật khẩu</label>
            <input type="password" id="password" name="password" autocomplete="new-password" required minlength="6" placeholder="Nhập mật khẩu (tối thiểu 6 ký tự)">
        </div>
        <div class="form-group">
            <label for="confirmPassword">Nhập lại mật khẩu</label>
            <input type="password" id="confirmPassword" name="confirmPassword" autocomplete="new-password" required placeholder="Xác nhận mật khẩu">
        </div>
        <button type="submit" class="btn btn-primary" style="width: 100%; margin-top: 6px;">Đăng ký</button>
    </form>
    <p style="margin-top: 14px; font-size: 0.92rem;">
        Đã có tài khoản? <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
    </p>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

